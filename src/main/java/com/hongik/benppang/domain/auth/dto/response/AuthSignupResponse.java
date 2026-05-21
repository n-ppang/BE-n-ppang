package com.hongik.benppang.domain.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthSignupResponse(
        @Schema(description = "생성된 사용자 ID", example = "1") Long userId,
        @Schema(description = "JWT 액세스 토큰", example = "eyJhbGciOiJIUzI1NiIsInR5c...") String accessToken) {

    public static AuthSignupResponse of(Long userId, String accessToken) {
        return new AuthSignupResponse(userId, accessToken);
    }
}
