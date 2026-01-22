package org.datarize.show_reservation.presentation;

import org.datarize.show_reservation.common.exception.LockAcquisitionFailedException;
import org.datarize.show_reservation.common.exception.NotInQueueException;
import org.datarize.show_reservation.common.exception.RateLimitExceededException;
import org.datarize.show_reservation.common.exception.SeatAlreadyTakenException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(LockAcquisitionFailedException.class)
    public ProblemDetail handleLockAcquisitionFailedException(LockAcquisitionFailedException e) {
        return ProblemDetail.forStatusAndDetail(e.getErrorCode().getHttpStatus(), e.getMessage());
    }

    @ExceptionHandler(SeatAlreadyTakenException.class)
    public ProblemDetail handleSeatAlreadyTakenException(SeatAlreadyTakenException e) {
        return ProblemDetail.forStatusAndDetail(e.getErrorCode().getHttpStatus(), e.getMessage());
    }

    @ExceptionHandler(RateLimitExceededException.class)
    public ProblemDetail handleRateLimitExceededException(RateLimitExceededException e) {
        return ProblemDetail.forStatusAndDetail(e.getErrorCode().getHttpStatus(), e.getMessage());
    }

    @ExceptionHandler(NotInQueueException.class)
    public ProblemDetail handleNotInQueueException(NotInQueueException e) {
        return ProblemDetail.forStatusAndDetail(e.getErrorCode().getHttpStatus(), e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgumentException(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleIllegalStateException(IllegalStateException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult()
            .getFieldErrors()
            .stream()
            .findFirst()
            .map(DefaultMessageSourceResolvable::getDefaultMessage)
            .orElse("잘못된 요청입니다.");

        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, message);
    }
}
