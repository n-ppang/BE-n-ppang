package com.hongik.benppang.domain.share.domain;

import static com.hongik.benppang.config.constant.TestShareConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.exception.CustomException;
import java.lang.reflect.Field;
import java.time.LocalDate;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ShareTest {

    @Nested
    class 나눔_게시글을_생성할_때 {

        @Test
        void create로_생성하면_입력값이_보관된다() {
            User author = createUser(AUTHOR_ID);

            Share share = Share.create(author, TITLE, CONTENT, IMAGE_URL, EXPIRATION_DATE);

            assertThat(share.getAuthor()).isSameAs(author);
            assertThat(share.getAuthorId()).isEqualTo(AUTHOR_ID);
            assertThat(share.getTitle()).isEqualTo(TITLE);
            assertThat(share.getContent()).isEqualTo(CONTENT);
            assertThat(share.getImageUrl()).isEqualTo(IMAGE_URL);
            assertThat(share.getExpirationDate()).isEqualTo(EXPIRATION_DATE);
        }
    }

    @Nested
    class 나눔_게시글을_수정할_때 {

        @Test
        void update를_호출하면_제목_내용_사진_유통기한이_변경된다() {
            Share share = Share.create(createUser(AUTHOR_ID), TITLE, CONTENT, IMAGE_URL, EXPIRATION_DATE);
            String newTitle = "유통기한 임박 우유 나눔(수정)";
            String newContent = "오늘 저녁까지 가능합니다.";
            String newImageUrl = "https://s3.url/milk_new.jpg";
            LocalDate newExpirationDate = LocalDate.of(2026, 6, 4);

            share.update(newTitle, newContent, newImageUrl, newExpirationDate);

            assertThat(share.getTitle()).isEqualTo(newTitle);
            assertThat(share.getContent()).isEqualTo(newContent);
            assertThat(share.getImageUrl()).isEqualTo(newImageUrl);
            assertThat(share.getExpirationDate()).isEqualTo(newExpirationDate);
        }
    }

    @Nested
    class 소유권을_검증할_때 {

        @Test
        void 작성자_본인이_호출하면_예외가_발생하지_않는다() {
            Share share = Share.create(createUser(AUTHOR_ID), TITLE, CONTENT, IMAGE_URL, EXPIRATION_DATE);

            assertThatNoException().isThrownBy(() -> share.validateOwnedBy(AUTHOR_ID));
        }

        @Test
        void 다른_사용자가_호출하면_SHARE_FORBIDDEN_예외가_발생한다() {
            Share share = Share.create(createUser(AUTHOR_ID), TITLE, CONTENT, IMAGE_URL, EXPIRATION_DATE);
            Long otherUserId = 999L;

            assertThatThrownBy(() -> share.validateOwnedBy(otherUserId))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(SHARE_FORBIDDEN);
        }
    }

    private static User createUser(Long id) {
        User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
        setId(user, id);
        return user;
    }

    private static void setId(User user, Long id) {
        try {
            Field field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalStateException("Failed to set id on User for test", e);
        }
    }
}
