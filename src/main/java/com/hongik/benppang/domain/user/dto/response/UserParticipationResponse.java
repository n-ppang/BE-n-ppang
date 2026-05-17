package com.hongik.benppang.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record UserParticipationResponse(
        @Schema(description = "게시글 ID", example = "2") Long postId,
        @Schema(description = "게시글 제목", example = "물티슈 10팩 나눔합니다") String title,
        @Schema(description = "게시글 상태", example = "CLOSED") String status,
        @Schema(description = "현재 참여 인원", example = "2") Integer currentParticipants,
        @Schema(description = "최대 모집 인원", example = "2") Integer maxParticipants,
        @Schema(description = "생성 일시", example = "2026-05-12T15:30:00") LocalDateTime createdAt) {

    public static UserParticipationResponse of(
            Long postId,
            String title,
            String status,
            Integer currentParticipants,
            Integer maxParticipants,
            LocalDateTime createdAt) {
        return new UserParticipationResponse(postId, title, status, currentParticipants, maxParticipants, createdAt);
    }
}
