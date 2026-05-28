package com.hongik.benppang.global.image.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@RequiredArgsConstructor
@ConfigurationProperties(prefix = "image")
public class ImageProperty {

    private final long maxBytes;
}
