package com.hongik.benppang.domain.user.dto.response;

import com.hongik.benppang.domain.post.domain.Post;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record UserPostSummaryResponse(
        @Schema(description = "게시글 ID", example = "1") Long postId,
        @Schema(description = "게시글 제목", example = "햇반 24개입 공동구매") String title,
        @Schema(description = "게시글 상태", example = "IN_PROGRESS") String status,
        @Schema(description = "현재 참여 인원", example = "3") Integer currentParticipants,
        @Schema(description = "최대 모집 인원", example = "4") Integer maxParticipants,
        @Schema(description = "생성 일시", example = "2026-05-13T12:00:00") LocalDateTime createdAt) {

    public static UserPostSummaryResponse of(
            Long postId,
            String title,
            String status,
            Integer currentParticipants,
            Integer maxParticipants,
            LocalDateTime createdAt) {
        return new UserPostSummaryResponse(postId, title, status, currentParticipants, maxParticipants, createdAt);
    }

    public static UserPostSummaryResponse from(Post post) {
        return new UserPostSummaryResponse(
                post.getId(),
                post.getTitle(),
                post.getStatus().name(),
                post.getCurrentParticipants(),
                post.getMaxParticipants(),
                post.getCreatedAt());
    }
}
