package com.hongik.benppang.domain.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AuthCheckStudentIdRequest(
        @Schema(description = "중복 검증할 학번", example = "C123456") @NotBlank String studentId) {}
