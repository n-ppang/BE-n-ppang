package com.hongik.benppang.domain.like.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record LikeCreateResponse(@Schema(description = "생성된 좋아요 ID", example = "1") Long likeId) {

    public static LikeCreateResponse of(Long likeId) {
        return new LikeCreateResponse(likeId);
    }
}
