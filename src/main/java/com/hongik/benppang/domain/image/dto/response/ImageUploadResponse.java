package com.hongik.benppang.domain.image.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ImageUploadResponse(
        @Schema(description = "업로드된 이미지의 공개 URL", example = "https://s3.url/posts/uuid.jpg") String imageUrl) {

    public static ImageUploadResponse of(String imageUrl) {
        return new ImageUploadResponse(imageUrl);
    }
}
