package org.datarize.show_reservation.common.exception;

public class RateLimitExceededException extends RuntimeException {
    private final ErrorCode errorCode;

    public RateLimitExceededException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public RateLimitExceededException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
