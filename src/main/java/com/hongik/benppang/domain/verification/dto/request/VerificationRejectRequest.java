package com.hongik.benppang.domain.verification.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record VerificationRejectRequest(
        @Schema(description = "거절 사유", example = "호수 정보가 보이지 않습니다. 다시 캡쳐해주세요.") @NotBlank String rejectReason) {}
