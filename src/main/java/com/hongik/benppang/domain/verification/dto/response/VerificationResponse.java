package com.hongik.benppang.domain.verification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record VerificationResponse(@Schema(description = "생성된 기숙사 인증 요청 ID", example = "1") Long verificationId) {

    public static VerificationResponse of(Long verificationId) {
        return new VerificationResponse(verificationId);
    }
}
