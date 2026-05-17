package com.hongik.benppang.domain.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthSignupResponse(@Schema(description = "생성된 사용자 ID", example = "1") Long userId) {

    public static AuthSignupResponse of(Long userId) {
        return new AuthSignupResponse(userId);
    }
}
