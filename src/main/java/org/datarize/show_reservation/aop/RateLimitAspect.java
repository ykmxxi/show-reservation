package org.datarize.show_reservation.aop;

import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.datarize.show_reservation.common.exception.ErrorCode;
import org.datarize.show_reservation.common.exception.RateLimitExceededException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
@Order(1)
public class RateLimitAspect {

    private final RateLimiterRegistry rateLimiterRegistry;
    private final MeterRegistry meterRegistry;
    private final ConcurrentHashMap<String, RateLimiter> userRateLimiters = new ConcurrentHashMap<>();

    private static final String METRIC_RATE_LIMIT_ATTEMPTS = "rate_limit_attempts";
    private static final String METRIC_RATE_LIMIT_EXCEEDED = "rate_limit_exceeded";
    private static final String TAG_USER = "user";
    private static final String TAG_LIMITER = "limiter";

    @Around("@annotation(org.datarize.show_reservation.aop.RateLimited)")
    public Object rateLimit(final ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimited rateLimited = method.getAnnotation(RateLimited.class);

        String userId = extractUserId(signature, joinPoint.getArgs(), rateLimited.keyExpression());
        String limiterName = rateLimited.name();
        String userLimiterKey = limiterName + ":" + userId;

        RateLimiter rateLimiter = getOrCreateRateLimiter(userLimiterKey, limiterName);

        recordAttempt(limiterName, userId);

        if (!rateLimiter.acquirePermission()) {
            recordExceeded(limiterName, userId);
            log.warn("Rate limit exceeded for user: {}, limiter: {}", userId, limiterName);
            throw new RateLimitExceededException(ErrorCode.RATE_LIMIT_EXCEEDED);
        }

        return joinPoint.proceed();
    }

    private String extractUserId(MethodSignature signature, Object[] args, String keyExpression) {
        Object value = CustomSpringELParser.getDynamicValue(
            signature.getParameterNames(),
            args,
            keyExpression
        );
        return value != null ? value.toString() : "anonymous";
    }

    private RateLimiter getOrCreateRateLimiter(String userLimiterKey, String baseLimiterName) {
        return userRateLimiters.computeIfAbsent(userLimiterKey, key -> {
            RateLimiterConfig baseConfig = rateLimiterRegistry
                .rateLimiter(baseLimiterName)
                .getRateLimiterConfig();

            return RateLimiter.of(userLimiterKey, baseConfig);
        });
    }

    private void recordAttempt(String limiterName, String userId) {
        meterRegistry.counter(METRIC_RATE_LIMIT_ATTEMPTS, TAG_LIMITER, limiterName, TAG_USER, userId).increment();
    }

    private void recordExceeded(String limiterName, String userId) {
        meterRegistry.counter(METRIC_RATE_LIMIT_EXCEEDED, TAG_LIMITER, limiterName, TAG_USER, userId).increment();
    }
}
