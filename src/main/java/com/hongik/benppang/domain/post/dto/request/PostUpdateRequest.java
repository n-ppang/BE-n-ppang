package com.hongik.benppang.domain.post.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PostUpdateRequest(
        @Schema(description = "게시글 제목", example = "수정된 햇반 24개입 공동구매") @NotBlank String title,
        @Schema(description = "상세 설명", example = "내용을 좀 바꿨습니다.") @NotBlank String content,
        @Schema(description = "대표 이미지 URL", example = "https://s3.url/hetbahn_new.jpg") @NotBlank String thumbnailUrl,
        @Schema(description = "상품 총 가격", example = "24000") @NotNull @Positive Long totalPrice,
        @Schema(description = "모집 최대 인원", example = "5") @NotNull @Positive Integer maxParticipants) {}
