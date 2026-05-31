package com.hongik.benppang.domain.share.dto.response;

import com.hongik.benppang.domain.share.domain.Share;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ShareListResponse(
        @Schema(description = "나눔 게시글 목록") List<Item> content,
        @Schema(description = "현재 페이지 번호", example = "0") Integer pageNumber,
        @Schema(description = "전체 페이지 수", example = "5") Integer totalPages,
        @Schema(description = "전체 게시글 수", example = "100") Long totalElements) {

    public static ShareListResponse of(
            List<Share> content, Integer pageNumber, Integer totalPages, Long totalElements) {
        List<Item> items = content.stream().map(Item::from).toList();
        return new ShareListResponse(items, pageNumber, totalPages, totalElements);
    }

    public record Item(
            @Schema(description = "나눔 게시글 ID", example = "1") Long shareId,
            @Schema(description = "게시글 제목", example = "유통기한 임박 우유 나눔") String title,
            @Schema(description = "제품 이미지 URL", example = "https://s3.url/milk.jpg") String imageUrl,
            @Schema(description = "유통기한(날짜)", example = "2026-06-05") LocalDate expirationDate,
            @Schema(description = "생성 일시", example = "2026-05-31T12:00:00") LocalDateTime createdAt) {

        public static Item from(Share share) {
            return new Item(
                    share.getId(),
                    share.getTitle(),
                    share.getImageUrl(),
                    share.getExpirationDate(),
                    share.getCreatedAt());
        }
    }
}
