package com.hongik.benppang.domain.image.domain;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.global.exception.CustomException;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class ImageValidator {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png");
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png");

    private final long maxBytes;

    public ImageValidator(@Value("${image.max-bytes}") long maxBytes) {
        this.maxBytes = maxBytes;
    }

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw CustomException.from(IMAGE_INVALID_FILE);
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw CustomException.from(IMAGE_INVALID_FILE);
        }
        if (file.getSize() > maxBytes) {
            throw CustomException.from(IMAGE_SIZE_EXCEEDED);
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw CustomException.from(IMAGE_INVALID_FORMAT);
        }
        if (!ALLOWED_EXTENSIONS.contains(extractExtension(originalFilename))) {
            throw CustomException.from(IMAGE_INVALID_FORMAT);
        }
    }

    public String extractExtension(String originalFilename) {
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == originalFilename.length() - 1) {
            return "";
        }
        return originalFilename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }
}
