package com.hongik.benppang.domain.comment.domain;

import static com.hongik.benppang.config.constant.TestCommentConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.exception.CustomException;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CommentTest {

    private static final Long AUTHOR_ID = 1L;

    @Nested
    class 소유권을_검증할_때 {

        @Test
        void 작성자_본인이_호출하면_예외가_발생하지_않는다() {
            Comment comment = Comment.create(null, createUser(AUTHOR_ID), null, COMMENT_CONTENT);

            assertThatNoException().isThrownBy(() -> comment.validateOwnedBy(AUTHOR_ID));
        }

        @Test
        void 다른_사용자가_호출하면_COMMENT_FORBIDDEN_예외가_발생한다() {
            Comment comment = Comment.create(null, createUser(AUTHOR_ID), null, COMMENT_CONTENT);
            Long otherUserId = 999L;

            assertThatThrownBy(() -> comment.validateOwnedBy(otherUserId))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(COMMENT_FORBIDDEN);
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
