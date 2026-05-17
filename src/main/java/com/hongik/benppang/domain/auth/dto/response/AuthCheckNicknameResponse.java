package com.hongik.benppang.domain.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthCheckNicknameResponse(@Schema(description = "사용 가능 여부", example = "true") boolean isAvailable) {

    public static AuthCheckNicknameResponse of(boolean isAvailable) {
        return new AuthCheckNicknameResponse(isAvailable);
    }
}
