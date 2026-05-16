package com.hongik.benppang.global.exception;

public record ErrorResponse(String errorCodeName, String errorMessage) {

    public static ErrorResponse from(ErrorCode errorCode) {
        return new ErrorResponse(errorCode.name(), errorCode.getMessage());
    }
}
