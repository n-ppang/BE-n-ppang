package com.hongik.benppang.domain.comment.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CommentCreateRequest(
        @Schema(description = "댓글 내용", example = "@길동길동 국산입니다.") @NotBlank String content,
        @Schema(description = "태그한 사용자 ID (없으면 null)", example = "2") Long taggedUserId) {}
