package com.hongik.benppang.domain.image.dao;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "image.s3")
public record S3Properties(String bucket, String region, String publicBaseUrl) {}
