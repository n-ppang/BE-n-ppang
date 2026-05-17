package com.hongik.benppang.domain.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthCheckStudentIdResponse(@Schema(description = "사용 가능 여부", example = "true") boolean isAvailable) {

    public static AuthCheckStudentIdResponse of(boolean isAvailable) {
        return new AuthCheckStudentIdResponse(isAvailable);
    }
}
