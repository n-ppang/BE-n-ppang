package com.hongik.benppang.config.helper;

import com.hongik.benppang.infra.s3.client.S3Client;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestS3Config {

    public static final String BASE_URL = "https://s3.test.com/";

    @Bean
    @Primary
    public S3Client testS3Client() {
        return new TestS3Client();
    }

    static class TestS3Client implements S3Client {

        @Override
        public String upload(String key, byte[] bytes, String contentType) {
            return BASE_URL + key;
        }
    }
}
