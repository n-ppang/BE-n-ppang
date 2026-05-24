package com.hongik.benppang.domain.image.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.image.dao.ImageStorage;
import com.hongik.benppang.domain.image.domain.ImageType;
import com.hongik.benppang.domain.image.domain.ImageValidator;
import com.hongik.benppang.domain.image.dto.response.ImageUploadResponse;
import com.hongik.benppang.global.exception.CustomException;
import java.io.IOException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageService {

    private final ImageValidator imageValidator;
    private final ImageStorage imageStorage;

    public ImageUploadResponse upload(MultipartFile file, ImageType type) {
        imageValidator.validate(file);

        String key = buildKey(type, file.getOriginalFilename());
        byte[] bytes = readBytes(file);
        String url = imageStorage.upload(key, bytes, file.getContentType());

        log.info("이미지 업로드 완료: type={}, key={}, url={}", type, key, url);
        return ImageUploadResponse.of(url);
    }

    private String buildKey(ImageType type, String originalFilename) {
        String extension = imageValidator.extractExtension(originalFilename);
        return type.getFolderPrefix() + "/" + UUID.randomUUID() + "." + extension;
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            log.error("이미지 파일 읽기 실패", e);
            throw CustomException.from(IMAGE_UPLOAD_FAILED);
        }
    }
}
