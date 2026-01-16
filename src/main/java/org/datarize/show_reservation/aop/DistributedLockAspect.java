package org.datarize.show_reservation.aop;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.datarize.show_reservation.common.exception.ErrorCode;
import org.datarize.show_reservation.common.exception.LockAcquisitionFailedException;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class DistributedLockAspect {

    private final RedissonClient redissonClient;
    private final MeterRegistry meterRegistry;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    private static final String REDISSON_LOCK_PREFIX = "LOCK:";
    private static final String METRIC_LOCK_ATTEMPTS = "distributed_lock_attempts";
    private static final String METRIC_LOCK_WAIT_TIME = "distributed_lock_wait_time";
    private static final String METRIC_LOCK_HOLD_TIME = "distributed_lock_hold_time";
    private static final String METRIC_LOCK_RELEASE_FAILURES = "distributed_lock_release_failures";
    private static final String METRIC_LOCK_TIMEOUT = "distributed_lock_timeout";
    private static final String TAG_RESOURCE = "resource";
    private static final String TAG_RESULT = "result";
    private static final String RESULT_SUCCESS = "success";
    private static final String RESULT_FAILURE = "failure";

    @Around("@annotation(org.datarize.show_reservation.aop.DistributedLock)")
    public Object lock(final ProceedingJoinPoint joinPoint) throws Throwable {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("redisLock");

        return circuitBreaker.executeCheckedSupplier(() -> {
            MethodSignature signature = (MethodSignature)joinPoint.getSignature();
            Method method = signature.getMethod();
            DistributedLock distributedLock = method.getAnnotation(DistributedLock.class);

            Object keyValue = CustomSpringELParser.getDynamicValue(signature.getParameterNames(), joinPoint.getArgs(),
                distributedLock.key());

            if (keyValue instanceof Collection<?> keys) {
                // Multi-Lock: 데드락 방지를 위해 정렬 후 락 획득
                List<String> sortedKeys = keys.stream()
                    .map(k -> REDISSON_LOCK_PREFIX + "seat:" + k)
                    .sorted()
                    .toList();

                RLock multiLock = redissonClient.getMultiLock(
                    sortedKeys.stream()
                        .map(redissonClient::getLock)
                        .toArray(RLock[]::new)
                );

                String resource = "seat";
                return executeWithLock(multiLock, joinPoint, distributedLock, resource, sortedKeys.toString());
            } else {
                // 단일 락 로직
                String key = REDISSON_LOCK_PREFIX + keyValue;
                String resource = extractResourceType(key);
                RLock rLock = redissonClient.getLock(key);
                return executeWithLock(rLock, joinPoint, distributedLock, resource, key);
            }
        });
    }

    private Object executeWithLock(RLock lock, ProceedingJoinPoint joinPoint, DistributedLock distributedLock,
        String resource, String keyInfo) throws Throwable {
        long waitStartTime = System.nanoTime();
        long lockAcquiredTime = 0;

        try {
            boolean available;
            if (distributedLock.leaseTime() == -1) {
                // Watchdog 모드: leaseTime 없이 tryLock (자동 갱신)
                available = lock.tryLock(distributedLock.waitTime(), distributedLock.timeUnit());
            } else {
                available = lock.tryLock(distributedLock.waitTime(), distributedLock.leaseTime(),
                    distributedLock.timeUnit());
            }

            if (!available) {
                recordLockAttempt(resource, RESULT_FAILURE);
                recordLockTimeout(resource);
                throw new LockAcquisitionFailedException(ErrorCode.LOCK_ACQUISITION_FAILED);
            }

            lockAcquiredTime = System.nanoTime();
            long waitTimeNanos = lockAcquiredTime - waitStartTime;
            recordLockAttempt(resource, RESULT_SUCCESS);
            recordLockWaitTime(resource, waitTimeNanos);

            log.info("Get Lock: {}, Thread: {}", keyInfo, Thread.currentThread().getName());
            return joinPoint.proceed();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            recordLockAttempt(resource, RESULT_FAILURE);
            throw new LockAcquisitionFailedException(ErrorCode.LOCK_ACQUISITION_FAILED, e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                try {
                    if (lockAcquiredTime > 0) {
                        long holdTimeNanos = System.nanoTime() - lockAcquiredTime;
                        recordLockHoldTime(resource, holdTimeNanos);
                    }
                    lock.unlock();
                    log.info("Unlock: {}, Thread: {}", keyInfo, Thread.currentThread().getName());
                } catch (Exception e) {
                    recordLockReleaseFailure(resource);
                    log.error("Failed to release lock: {}", keyInfo, e);
                    throw e;
                }
            }
        }
    }

    private String extractResourceType(String key) {
        String keyWithoutPrefix = key.startsWith(REDISSON_LOCK_PREFIX)
            ? key.substring(REDISSON_LOCK_PREFIX.length())
            : key;
        int colonIndex = keyWithoutPrefix.indexOf(':');
        return colonIndex > 0 ? keyWithoutPrefix.substring(0, colonIndex) : keyWithoutPrefix;
    }

    private void recordLockAttempt(String resource, String result) {
        meterRegistry.counter(METRIC_LOCK_ATTEMPTS, TAG_RESOURCE, resource, TAG_RESULT, result).increment();
    }

    private void recordLockWaitTime(String resource, long waitTimeNanos) {
        Timer.builder(METRIC_LOCK_WAIT_TIME)
            .tag(TAG_RESOURCE, resource)
            .publishPercentileHistogram(true)
            .register(meterRegistry)
            .record(waitTimeNanos, TimeUnit.NANOSECONDS);
    }

    private void recordLockHoldTime(String resource, long holdTimeNanos) {
        Timer.builder(METRIC_LOCK_HOLD_TIME)
            .tag(TAG_RESOURCE, resource)
            .publishPercentileHistogram(true)
            .register(meterRegistry)
            .record(holdTimeNanos, TimeUnit.NANOSECONDS);
    }

    private void recordLockReleaseFailure(String resource) {
        meterRegistry.counter(METRIC_LOCK_RELEASE_FAILURES, TAG_RESOURCE, resource).increment();
    }

    private void recordLockTimeout(String resource) {
        meterRegistry.counter(METRIC_LOCK_TIMEOUT, TAG_RESOURCE, resource).increment();
    }
}
