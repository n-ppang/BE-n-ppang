package com.hongik.benppang.domain.post.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record PostCloseRequest(
        @Schema(description = "카카오 오픈채팅 링크", example = "https://open.kakao.com/o/sometoken") @NotBlank
                String openChatLink) {}
