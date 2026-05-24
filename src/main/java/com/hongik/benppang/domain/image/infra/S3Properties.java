package com.hongik.benppang.domain.image.infra;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "image.s3")
public record S3Properties(String bucket, String region, String publicBaseUrl) {}
