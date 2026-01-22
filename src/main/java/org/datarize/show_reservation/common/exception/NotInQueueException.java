package org.datarize.show_reservation.common.exception;

public class NotInQueueException extends RuntimeException {
    private final ErrorCode errorCode;

    public NotInQueueException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public NotInQueueException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
