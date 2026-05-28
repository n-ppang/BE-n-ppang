package com.hongik.benppang.infra.s3.client;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.global.exception.CustomException;
import com.hongik.benppang.infra.s3.config.S3Properties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Slf4j
@Component
@RequiredArgsConstructor
public class S3ClientImpl implements S3Client {

    private final S3Properties s3Properties;
    private final software.amazon.awssdk.services.s3.S3Client s3Client;

    @Override
    public String upload(String key, byte[] bytes, String contentType) {
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(s3Properties.bucket())
                    .key(key)
                    .contentType(contentType)
                    .build();
            s3Client.putObject(request, RequestBody.fromBytes(bytes));
            String url = resolvePublicUrl(key);
            log.info("이미지 업로드 성공: key={}, size={}bytes", key, bytes.length);
            return url;
        } catch (SdkException e) {
            log.error("S3 업로드 실패: key={}", key, e);
            throw CustomException.from(IMAGE_UPLOAD_FAILED);
        }
    }

    private String resolvePublicUrl(String key) {
        String baseUrl = s3Properties.publicBaseUrl();
        if (baseUrl.endsWith("/")) {
            return baseUrl + key;
        }
        return baseUrl + "/" + key;
    }
}
