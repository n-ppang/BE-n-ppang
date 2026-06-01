package com.hongik.benppang.domain.post.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.user.domain.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record PostDetailResponse(
        @Schema(description = "게시글 ID", example = "1") Long postId,
        @Schema(description = "게시글 제목", example = "햇반 24개입 공동구매") String title,
        @Schema(description = "상세 설명", example = "같이 구매해서 나눌 분 찾습니다.") String content,
        @Schema(description = "대표 이미지 URL", example = "https://s3.url/hetbahn.jpg") String thumbnailUrl,
        @Schema(description = "상품 총 가격", example = "24000") Long totalPrice,
        @Schema(description = "1인당 가격", example = "6000") Long pricePerPerson,
        @Schema(description = "현재 참여 인원", example = "3") Integer currentParticipants,
        @Schema(description = "최대 모집 인원", example = "4") Integer maxParticipants,
        @Schema(description = "게시글 상태", example = "IN_PROGRESS") String status,
        @Schema(description = "카카오 오픈채팅 링크", example = "https://open.kakao.com/o/sometoken") String openChatLink,
        @Schema(description = "작성자 정보") Author author,
        @JsonProperty("isParticipate") @Schema(description = "현재 로그인한 사용자의 참여 여부", example = "true")
                boolean isParticipate,
        @Schema(description = "생성 일시", example = "2026-05-13T12:00:00") LocalDateTime createdAt) {

    public static PostDetailResponse of(Post post, User author, boolean isParticipate) {
        return new PostDetailResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getThumbnailUrl(),
                post.getTotalPrice(),
                post.getPricePerPerson(),
                post.getCurrentParticipants(),
                post.getMaxParticipants(),
                post.getStatus().name(),
                post.getOpenChatLink(),
                Author.of(author),
                isParticipate,
                post.getCreatedAt());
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
