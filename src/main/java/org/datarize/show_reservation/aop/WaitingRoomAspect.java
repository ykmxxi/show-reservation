package org.datarize.show_reservation.aop;

import java.lang.reflect.Method;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.datarize.show_reservation.application.WaitingRoomService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
@Order(0)  // RateLimitAspect(1) 전에 실행
public class WaitingRoomAspect {

    private final WaitingRoomService waitingRoomService;

    @Around("@annotation(waitingRoom)")
    public Object validateQueue(ProceedingJoinPoint joinPoint, WaitingRoom waitingRoom) throws Throwable {
        MethodSignature signature = (MethodSignature)joinPoint.getSignature();
        Method method = signature.getMethod();

        Long showId = extractShowId(signature, joinPoint.getArgs(), waitingRoom.showIdExpression());
        String userId = extractUserId(signature, joinPoint.getArgs(), waitingRoom.userIdExpression());

        log.debug("Validating queue for showId: {}, userId: {}", showId, userId);

        // 활성 사용자 검증
        waitingRoomService.validateActiveUser(showId, userId);

        return joinPoint.proceed();
    }

    private Long extractShowId(MethodSignature signature, Object[] args, String expression) {
        Object value = CustomSpringELParser.getDynamicValue(
            signature.getParameterNames(),
            args,
            expression
        );
        if (value instanceof Long) {
            return (Long)value;
        }
        if (value instanceof Number) {
            return ((Number)value).longValue();
        }
        throw new IllegalArgumentException("showId must be a number");
    }

    private String extractUserId(MethodSignature signature, Object[] args, String expression) {
        Object value = CustomSpringELParser.getDynamicValue(
            signature.getParameterNames(),
            args,
            expression
        );
        return value != null ? value.toString() : "anonymous";
    }
}
