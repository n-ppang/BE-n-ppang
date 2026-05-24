package com.hongik.benppang.domain.image.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ImageType {
    POST("posts"),
    VERIFICATION("verifications");

    private final String folderPrefix;
}
