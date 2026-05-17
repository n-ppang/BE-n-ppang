package com.hongik.benppang.domain.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthLoginResponse(
        @Schema(description = "JWT 액세스 토큰", example = "eyJhbGciOiJIUzI1NiIsInR5c...") String accessToken) {

    public static AuthLoginResponse of(String accessToken) {
        return new AuthLoginResponse(accessToken);
    }
}
