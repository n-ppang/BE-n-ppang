package com.hongik.benppang.domain.image.application;

import com.hongik.benppang.domain.image.domain.ImageValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ImageConfig {

    @Bean
    public ImageValidator imageValidator(@Value("${image.max-bytes}") long maxBytes) {
        return new ImageValidator(maxBytes);
    }
}
