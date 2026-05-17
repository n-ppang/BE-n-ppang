package com.hongik.benppang.domain.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AuthSignupRequest(
        @Schema(description = "거주 기숙사", example = "제2기숙사") @NotBlank String dormitory,
        @Schema(description = "거주 호수", example = "101호") @NotBlank String roomNumber,
        @Schema(description = "학번", example = "C123456") @NotBlank String studentId,
        @Schema(description = "실명", example = "홍길동") @NotBlank String name,
        @Schema(description = "닉네임", example = "길동쓰") @NotBlank String nickname,
        @Schema(description = "비밀번호", example = "securePassword123!") @NotBlank String password) {}
