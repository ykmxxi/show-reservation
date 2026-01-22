package org.datarize.show_reservation.common.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // 4xx
    NOT_FOUND(HttpStatus.NOT_FOUND, "대상을 찾을 수 없습니다."),
    INVALID_ARGUMENT(HttpStatus.BAD_REQUEST, "잘못된 인자입니다."),
    LOCK_ACQUISITION_FAILED(HttpStatus.CONFLICT, "좌석을 예약하는 중입니다. 잠시 후 다시 시도해주세요."),
    SEAT_ALREADY_TAKEN(HttpStatus.CONFLICT, "이미 예약된 좌석입니다."),
    RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "요청이 너무 많습니다. 잠시 후 다시 시도해주세요."),
    NOT_IN_QUEUE(HttpStatus.FORBIDDEN, "대기열에 등록되지 않았습니다. 먼저 대기열에 진입해주세요."),
    QUEUE_POSITION_EXPIRED(HttpStatus.FORBIDDEN, "대기열 순번이 만료되었습니다. 다시 진입해주세요."),

    // 5xx
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버에 오류가 발생했습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
