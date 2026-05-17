package com.hongik.benppang.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserVerificationResponse(@Schema(description = "생성된 기숙사 인증 요청 ID", example = "1") Long verificationId) {

    public static UserVerificationResponse of(Long verificationId) {
        return new UserVerificationResponse(verificationId);
    }
}
