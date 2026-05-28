package com.hongik.benppang.global.image.config;

import com.hongik.benppang.domain.image.domain.ImageValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(ImageProperty.class)
public class ImageConfig {

    private final ImageProperty imageProperty;

    @Bean
    public ImageValidator imageValidator() {
        return new ImageValidator(imageProperty.getMaxBytes());
    }
}
