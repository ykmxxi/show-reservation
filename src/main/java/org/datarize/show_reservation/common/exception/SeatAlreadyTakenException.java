package org.datarize.show_reservation.common.exception;

public class SeatAlreadyTakenException extends RuntimeException {
    private final ErrorCode errorCode;

    public SeatAlreadyTakenException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
