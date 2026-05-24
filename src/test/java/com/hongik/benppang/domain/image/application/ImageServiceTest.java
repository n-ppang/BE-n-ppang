package com.hongik.benppang.domain.image.application;

import static com.hongik.benppang.config.constant.TestImageConstant.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.config.helper.FakeImageStorage;
import com.hongik.benppang.domain.image.domain.ImageType;
import com.hongik.benppang.domain.image.dto.response.ImageUploadResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;

class ImageServiceTest extends BaseIntegrationTest {

    @Autowired
    private ImageService imageService;

    @Autowired
    private FakeImageStorage fakeImageStorage;

    @BeforeEach
    void resetStorage() {
        fakeImageStorage.clear();
    }

    @Nested
    class 이미지를_업로드할_때 {

        @Test
        void POST_타입이면_posts_prefix로_저장되고_저장된_url이_반환된다() {
            MockMultipartFile file = new MockMultipartFile("file", JPG_FILENAME, JPEG_CONTENT_TYPE, SMALL_JPEG_BYTES);

            ImageUploadResponse response = imageService.upload(file, ImageType.POST);

            assertThat(response.imageUrl()).isNotBlank();
            assertThat(fakeImageStorage.getUploadedKeys()).hasSize(1);
            String uploadedKey = fakeImageStorage.getUploadedKeys().get(0);
            assertThat(uploadedKey).startsWith("posts/");
            assertThat(uploadedKey).endsWith(".jpg");
            assertThat(response.imageUrl()).contains(uploadedKey);
        }

        @Test
        void VERIFICATION_타입이면_verifications_prefix로_저장된다() {
            MockMultipartFile file = new MockMultipartFile("file", PNG_FILENAME, PNG_CONTENT_TYPE, SMALL_PNG_BYTES);

            imageService.upload(file, ImageType.VERIFICATION);

            String uploadedKey = fakeImageStorage.getUploadedKeys().get(0);
            assertThat(uploadedKey).startsWith("verifications/");
            assertThat(uploadedKey).endsWith(".png");
        }

        @Test
        void 동일_타입을_여러번_업로드해도_매번_고유한_key가_생성된다() {
            MockMultipartFile file = new MockMultipartFile("file", JPG_FILENAME, JPEG_CONTENT_TYPE, SMALL_JPEG_BYTES);

            imageService.upload(file, ImageType.POST);
            imageService.upload(file, ImageType.POST);

            assertThat(fakeImageStorage.getUploadedKeys()).hasSize(2);
            assertThat(fakeImageStorage.getUploadedKeys().get(0))
                    .isNotEqualTo(fakeImageStorage.getUploadedKeys().get(1));
        }
    }
}
