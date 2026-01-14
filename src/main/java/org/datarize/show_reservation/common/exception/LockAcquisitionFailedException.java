package org.datarize.show_reservation.common.exception;

public class LockAcquisitionFailedException extends RuntimeException {
    private final ErrorCode errorCode;

    public LockAcquisitionFailedException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public LockAcquisitionFailedException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
