package com.hongik.benppang.domain.image.infra;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.global.exception.CustomException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Slf4j
@Component
@ConditionalOnProperty(name = "image.storage", havingValue = "s3", matchIfMissing = true)
@RequiredArgsConstructor
public class S3ImageStorage implements ImageStorage {

    private final S3Properties s3Properties;
    private final S3Client s3Client;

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
