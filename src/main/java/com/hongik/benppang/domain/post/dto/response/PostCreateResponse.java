package com.hongik.benppang.domain.post.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record PostCreateResponse(@Schema(description = "생성된 게시글 ID", example = "1") Long postId) {

    public static PostCreateResponse of(Long postId) {
        return new PostCreateResponse(postId);
    }
}
