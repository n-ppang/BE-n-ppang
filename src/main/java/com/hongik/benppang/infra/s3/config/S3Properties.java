package com.hongik.benppang.infra.s3.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "image.s3")
public record S3Properties(String bucket, String region, String publicBaseUrl, Credentials credentials) {

    public record Credentials(String accessKey, String secretKey) {}
}
