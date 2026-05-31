package com.hongik.benppang.domain.participation.domain;

import static com.hongik.benppang.config.constant.TestPostConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.user.domain.User;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

class ParticipationTest {

    @Test
    void create로_생성하면_post와_user가_보관된다() {
        User author = createUser(AUTHOR_ID);
        User participant = createUser(2L);
        Post post = Post.create(author, TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, MAX_PARTICIPANTS, OPEN_CHAT_LINK);

        Participation participation = Participation.create(post, participant);

        assertThat(participation.getPost()).isSameAs(post);
        assertThat(participation.getUser()).isSameAs(participant);
        assertThat(participation.getUserId()).isEqualTo(2L);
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
