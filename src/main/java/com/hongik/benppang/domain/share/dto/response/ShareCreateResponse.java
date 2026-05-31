package com.hongik.benppang.domain.share.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ShareCreateResponse(@Schema(description = "생성된 나눔 게시글 ID", example = "1") Long shareId) {

    public static ShareCreateResponse of(Long shareId) {
        return new ShareCreateResponse(shareId);
    }
}
