package org.datarize.show_reservation.aop;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.datarize.show_reservation.common.exception.ErrorCode;
import org.datarize.show_reservation.common.exception.LockAcquisitionFailedException;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class DistributedLockAspect {
    private final RedissonClient redissonClient;
    private final MeterRegistry meterRegistry;

    private static final String REDISSON_LOCK_PREFIX = "LOCK:";
    private static final String METRIC_LOCK_ATTEMPTS = "distributed_lock_attempts";
    private static final String METRIC_LOCK_WAIT_TIME = "distributed_lock_wait_time";
    private static final String TAG_RESOURCE = "resource";
    private static final String TAG_RESULT = "result";
    private static final String RESULT_SUCCESS = "success";
    private static final String RESULT_FAILURE = "failure";

    @Around("@annotation(org.datarize.show_reservation.aop.DistributedLock)")
    public Object lock(final ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        DistributedLock distributedLock = method.getAnnotation(DistributedLock.class);

        String key = REDISSON_LOCK_PREFIX + CustomSpringELParser.getDynamicValue(signature.getParameterNames(), joinPoint.getArgs(), distributedLock.key());
        String resource = extractResourceType(key);
        RLock rLock = redissonClient.getLock(key);

        long startTime = System.nanoTime();
        try {
            boolean available = rLock.tryLock(distributedLock.waitTime(), distributedLock.leaseTime(), distributedLock.timeUnit());
            if (!available) {
                recordLockAttempt(resource, RESULT_FAILURE);
                throw new LockAcquisitionFailedException(ErrorCode.LOCK_ACQUISITION_FAILED);
            }

            long waitTimeNanos = System.nanoTime() - startTime;
            recordLockAttempt(resource, RESULT_SUCCESS);
            recordLockWaitTime(resource, waitTimeNanos);

            log.info("Get Lock: {}, Thread: {}", key, Thread.currentThread().getName());
            return joinPoint.proceed();
        } catch (InterruptedException e) {
            recordLockAttempt(resource, RESULT_FAILURE);
            throw new LockAcquisitionFailedException(ErrorCode.LOCK_ACQUISITION_FAILED, e);
        } finally {
            if (rLock.isHeldByCurrentThread()) {
                rLock.unlock();
                log.info("Unlock: {}, Thread: {}", key, Thread.currentThread().getName());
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
}
