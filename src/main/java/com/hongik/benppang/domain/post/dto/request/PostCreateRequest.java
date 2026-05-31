package com.hongik.benppang.domain.post.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PostCreateRequest(
        @Schema(description = "게시글 제목", example = "햇반 24개입 공동구매") @NotBlank String title,
        @Schema(description = "상세 설명", example = "같이 구매해서 나눌 분 찾습니다.") @NotBlank String content,
        @Schema(description = "대표 이미지 URL", example = "https://s3.url/hetbahn.jpg") @NotBlank String thumbnailUrl,
        @Schema(description = "상품 총 가격", example = "24000") @NotNull @Positive Long totalPrice,
        @Schema(description = "모집 최대 인원", example = "4") @NotNull @Positive Integer maxParticipants,
        @Schema(description = "카카오 오픈채팅 링크", example = "https://open.kakao.com/o/sometoken") @NotBlank
                String openChatLink) {}
