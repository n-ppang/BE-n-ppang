package com.hongik.benppang.domain.post.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

public record PostListResponse(
        @Schema(description = "게시글 목록") List<Item> content,
        @Schema(description = "현재 페이지 번호", example = "0") Integer pageNumber,
        @Schema(description = "전체 페이지 수", example = "5") Integer totalPages,
        @Schema(description = "전체 게시글 수", example = "100") Long totalElements) {

    public static PostListResponse of(List<Item> content, Integer pageNumber, Integer totalPages, Long totalElements) {
        return new PostListResponse(content, pageNumber, totalPages, totalElements);
    }

    public record Item(
            @Schema(description = "게시글 ID", example = "1") Long postId,
            @Schema(description = "게시글 제목", example = "햇반 24개입 공동구매") String title,
            @Schema(description = "대표 이미지 URL", example = "https://s3.url/hetbahn.jpg") String thumbnailUrl,
            @Schema(description = "상품 총 가격", example = "24000") Long totalPrice,
            @Schema(description = "1인당 가격", example = "8000") Long pricePerPerson,
            @Schema(description = "현재 참여 인원", example = "3") Integer currentParticipants,
            @Schema(description = "최대 모집 인원", example = "4") Integer maxParticipants,
            @Schema(description = "좋아요 수", example = "5") Integer likeCount,
            @Schema(description = "게시글 상태", example = "IN_PROGRESS") String status,
            @Schema(description = "생성 일시", example = "2026-05-13T12:00:00") LocalDateTime createdAt) {}
}
