package org.datarize.show_reservation.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface WaitingRoom {
    String showIdExpression() default "#showId";

    String userIdExpression() default "#request.userId";
}
