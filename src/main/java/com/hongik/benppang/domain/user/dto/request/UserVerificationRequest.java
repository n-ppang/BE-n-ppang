package com.hongik.benppang.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record UserVerificationRequest(
        @Schema(description = "기숙사 거주 증명 이미지 URL", example = "https://s3.bucket.url/images/verify.png") @NotBlank
                String imageUrl) {}
