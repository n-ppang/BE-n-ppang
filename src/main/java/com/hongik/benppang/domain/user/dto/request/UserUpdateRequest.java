package com.hongik.benppang.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record UserUpdateRequest(
        @Schema(description = "변경할 닉네임", example = "새로운닉네임") String nickname,
        @Schema(description = "현재 비밀번호", example = "securePassword123!") @NotBlank String currentPassword,
        @Schema(description = "변경할 비밀번호", example = "newSecurePassword123!") String newPassword) {}
