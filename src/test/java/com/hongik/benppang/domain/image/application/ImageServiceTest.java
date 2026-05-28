package com.hongik.benppang.domain.image.application;

import static com.hongik.benppang.config.constant.TestImageConstant.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.image.domain.ImageType;
import com.hongik.benppang.domain.image.dto.response.ImageUploadResponse;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;

class ImageServiceTest extends BaseIntegrationTest {

    @Autowired
    private ImageService imageService;

    @Nested
    class 이미지를_업로드할_때 {

        @Test
        void POST_타입이면_posts_prefix로_저장되고_저장된_url이_반환된다() {
            // given
            MockMultipartFile file = new MockMultipartFile("file", JPG_FILENAME, JPEG_CONTENT_TYPE, SMALL_JPEG_BYTES);

            // when
            ImageUploadResponse response = imageService.upload(file, ImageType.POST);

            // then
            assertThat(response.imageUrl()).contains("posts/");
            assertThat(response.imageUrl()).isNotBlank();
        }

        @Test
        void VERIFICATION_타입이면_verifications_prefix로_저장된다() {
            MockMultipartFile file = new MockMultipartFile("file", PNG_FILENAME, PNG_CONTENT_TYPE, SMALL_PNG_BYTES);

            ImageUploadResponse response = imageService.upload(file, ImageType.VERIFICATION);

            assertThat(response.imageUrl()).contains("verifications/");
            assertThat(response.imageUrl()).endsWith(".png");
        }
    }
}
