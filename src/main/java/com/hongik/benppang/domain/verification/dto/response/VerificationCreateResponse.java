package com.hongik.benppang.domain.verification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record VerificationCreateResponse(@Schema(description = "생성된 기숙사 인증 요청 ID", example = "1") Long verificationId) {

    public static VerificationCreateResponse of(Long verificationId) {
        return new VerificationCreateResponse(verificationId);
    }
}
