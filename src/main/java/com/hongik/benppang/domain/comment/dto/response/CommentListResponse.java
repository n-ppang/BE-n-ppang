package com.hongik.benppang.domain.comment.dto.response;

import com.hongik.benppang.domain.comment.domain.Comment;
import com.hongik.benppang.domain.user.domain.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record CommentListResponse(
        @Schema(description = "댓글 ID", example = "1") Long commentId,
        @Schema(description = "댓글 내용", example = "원산지가 어디인가요?") String content,
        @Schema(description = "작성자 정보") Author author,
        @Schema(description = "태그된 사용자 정보 (없으면 null)", nullable = true) Author taggedUser,
        @Schema(description = "작성 일시", example = "2026-05-13T12:10:00") LocalDateTime createdAt) {

    public static CommentListResponse from(Comment comment) {
        return new CommentListResponse(
                comment.getId(),
                comment.getContent(),
                Author.from(comment.getAuthor()),
                Author.from(comment.getTaggedUser()),
                comment.getCreatedAt());
    }

    public record Author(
            @Schema(description = "사용자 ID", example = "2") Long userId,
            @Schema(description = "사용자 닉네임", example = "길동길동") String nickname) {

        public static Author from(User user) {
            if (user == null) {
                return null;
            }
            return new Author(user.getId(), user.getNickname());
        }
    }
}
