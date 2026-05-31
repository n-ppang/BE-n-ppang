package com.hongik.benppang.domain.share.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ShareUpdateRequest(
        @Schema(description = "게시글 제목", example = "유통기한 임박 우유 나눔(수정)") @NotBlank String title,
        @Schema(description = "상세 설명", example = "오늘 저녁까지 가능합니다.") @NotBlank String content,
        @Schema(description = "제품 이미지 URL", example = "https://s3.url/milk_new.jpg") @NotBlank String imageUrl,
        @Schema(description = "유통기한(날짜)", example = "2026-06-04") @NotNull LocalDate expirationDate) {}
