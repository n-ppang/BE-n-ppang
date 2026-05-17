package com.hongik.benppang.domain.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AuthLoginRequest(
        @Schema(description = "학번", example = "C123456") @NotBlank String studentId,
        @Schema(description = "비밀번호", example = "securePassword123!") @NotBlank String password) {}
