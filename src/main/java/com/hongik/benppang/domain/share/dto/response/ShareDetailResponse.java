package com.hongik.benppang.domain.share.dto.response;

import com.hongik.benppang.domain.share.domain.Share;
import com.hongik.benppang.domain.user.domain.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ShareDetailResponse(
        @Schema(description = "나눔 게시글 ID", example = "1") Long shareId,
        @Schema(description = "게시글 제목", example = "유통기한 임박 우유 나눔") String title,
        @Schema(description = "상세 설명", example = "내일까지 드실 분 가져가세요.") String content,
        @Schema(description = "제품 이미지 URL", example = "https://s3.url/milk.jpg") String imageUrl,
        @Schema(description = "유통기한(날짜)", example = "2026-06-05") LocalDate expirationDate,
        @Schema(description = "작성자 정보") Author author,
        @Schema(description = "생성 일시", example = "2026-05-31T12:00:00") LocalDateTime createdAt) {

    public static ShareDetailResponse of(Share share, User author) {
        return new ShareDetailResponse(
                share.getId(),
                share.getTitle(),
                share.getContent(),
                share.getImageUrl(),
                share.getExpirationDate(),
                Author.of(author),
                share.getCreatedAt());
    }

    public record Author(
            @Schema(description = "작성자 ID", example = "1") Long userId,
            @Schema(description = "작성자 닉네임", example = "길동쓰") String nickname,
            @Schema(description = "작성자 호수", example = "101호") String roomNumber) {

        public static Author of(User user) {
            return new Author(user.getId(), user.getNickname(), user.getRoomNumber());
        }
    }
}
