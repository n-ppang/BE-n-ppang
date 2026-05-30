package com.hongik.benppang.domain.image.domain;

import static com.hongik.benppang.config.constant.TestImageConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.global.exception.CustomException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class ImageValidatorTest {

    private final ImageValidator validator = new ImageValidator(MAX_BYTES);

    @Nested
    class 정상_요청일_때 {

        @Test
        void jpg_파일이면_통과한다() {
            MockMultipartFile file = new MockMultipartFile("file", JPG_FILENAME, JPEG_CONTENT_TYPE, SMALL_JPEG_BYTES);

            assertThatCode(() -> validator.validate(file)).doesNotThrowAnyException();
        }

        @Test
        void jpeg_파일이면_통과한다() {
            MockMultipartFile file = new MockMultipartFile("file", JPEG_FILENAME, JPEG_CONTENT_TYPE, SMALL_JPEG_BYTES);

            assertThatCode(() -> validator.validate(file)).doesNotThrowAnyException();
        }

        @Test
        void png_파일이면_통과한다() {
            MockMultipartFile file = new MockMultipartFile("file", PNG_FILENAME, PNG_CONTENT_TYPE, SMALL_PNG_BYTES);

            assertThatCode(() -> validator.validate(file)).doesNotThrowAnyException();
        }
    }

    @Nested
    class 형식_위반일_때 {

        @Test
        void content_type이_image_jpeg_png가_아니면_IMAGE_INVALID_FORMAT_예외가_발생한다() {
            MockMultipartFile file = new MockMultipartFile("file", GIF_FILENAME, GIF_CONTENT_TYPE, new byte[] {1});

            assertThatThrownBy(() -> validator.validate(file))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(IMAGE_INVALID_FORMAT);
        }

        @Test
        void 파일_확장자가_jpg_jpeg_png가_아니면_IMAGE_INVALID_FORMAT_예외가_발생한다() {
            MockMultipartFile file = new MockMultipartFile("file", "sample.bmp", JPEG_CONTENT_TYPE, SMALL_JPEG_BYTES);

            assertThatThrownBy(() -> validator.validate(file))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(IMAGE_INVALID_FORMAT);
        }

        @Test
        void content_type이_null이면_IMAGE_INVALID_FORMAT_예외가_발생한다() {
            MockMultipartFile file = new MockMultipartFile("file", JPG_FILENAME, null, SMALL_JPEG_BYTES);

            assertThatThrownBy(() -> validator.validate(file))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(IMAGE_INVALID_FORMAT);
        }
    }

    @Nested
    class 빈_파일일_때 {

        @Test
        void 비어있는_파일이면_IMAGE_INVALID_FILE_예외가_발생한다() {
            MockMultipartFile file = new MockMultipartFile("file", JPG_FILENAME, JPEG_CONTENT_TYPE, new byte[0]);

            assertThatThrownBy(() -> validator.validate(file))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(IMAGE_INVALID_FILE);
        }

        @Test
        void 파일명이_없으면_IMAGE_INVALID_FILE_예외가_발생한다() {
            MockMultipartFile file = new MockMultipartFile("file", null, JPEG_CONTENT_TYPE, SMALL_JPEG_BYTES);

            assertThatThrownBy(() -> validator.validate(file))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(IMAGE_INVALID_FILE);
        }
    }

    @Nested
    class 사이즈_초과일_때 {

        @Test
        void 허용_크기를_초과하면_IMAGE_SIZE_EXCEEDED_예외가_발생한다() {
            byte[] oversize = new byte[MAX_BYTES + 1];
            MockMultipartFile file = new MockMultipartFile("file", JPG_FILENAME, JPEG_CONTENT_TYPE, oversize);

            assertThatThrownBy(() -> validator.validate(file))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(IMAGE_SIZE_EXCEEDED);
        }
    }
}
