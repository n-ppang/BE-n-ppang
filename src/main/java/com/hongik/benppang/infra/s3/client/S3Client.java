package com.hongik.benppang.infra.s3.client;

public interface S3Client {

    String upload(String key, byte[] bytes, String contentType);
}
