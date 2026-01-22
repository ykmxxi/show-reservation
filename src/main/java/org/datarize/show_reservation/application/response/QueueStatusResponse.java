package org.datarize.show_reservation.application.response;

public record QueueStatusResponse(
    QueueStatus status,
    Long position,
    Integer estimatedWaitSeconds
) {
    public enum QueueStatus {
        ACTIVE, WAITING
    }

    public static QueueStatusResponse active() {
        return new QueueStatusResponse(QueueStatus.ACTIVE, null, null);
    }

    public static QueueStatusResponse waiting(long position, int estimatedWaitSeconds) {
        return new QueueStatusResponse(QueueStatus.WAITING, position, estimatedWaitSeconds);
    }
}
