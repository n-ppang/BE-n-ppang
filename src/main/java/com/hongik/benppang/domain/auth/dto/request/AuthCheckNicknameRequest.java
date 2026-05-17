package com.hongik.benppang.domain.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AuthCheckNicknameRequest(
        @Schema(description = "중복 검증할 닉네임", example = "길동쓰") @NotBlank String nickname) {}
