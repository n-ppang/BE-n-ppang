package com.hongik.benppang.domain.post.domain;

import static com.hongik.benppang.config.constant.TestPostConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.exception.CustomException;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PostTest {

    @Nested
    class 게시글을_생성할_때 {

        @Test
        void create로_생성하면_입력값이_보관된다() {
            User author = createUser(AUTHOR_ID);
            Post post =
                    Post.create(author, TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, MAX_PARTICIPANTS, OPEN_CHAT_LINK);

            assertThat(post.getAuthor()).isSameAs(author);
            assertThat(post.getAuthorId()).isEqualTo(AUTHOR_ID);
            assertThat(post.getTitle()).isEqualTo(TITLE);
            assertThat(post.getContent()).isEqualTo(CONTENT);
            assertThat(post.getThumbnailUrl()).isEqualTo(THUMBNAIL_URL);
            assertThat(post.getTotalPrice()).isEqualTo(TOTAL_PRICE);
            assertThat(post.getMaxParticipants()).isEqualTo(MAX_PARTICIPANTS);
            assertThat(post.getOpenChatLink()).isEqualTo(OPEN_CHAT_LINK);
        }

        @Test
        void create로_생성하면_currentParticipants는_1로_초기화된다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);

            assertThat(post.getCurrentParticipants()).isEqualTo(1);
        }

        @Test
        void create로_생성하면_status는_IN_PROGRESS로_초기화된다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);

            assertThat(post.getStatus()).isEqualTo(PostStatus.IN_PROGRESS);
        }

        @Test
        void create로_생성하면_openChatLink가_저장된다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);

            assertThat(post.getOpenChatLink()).isEqualTo(OPEN_CHAT_LINK);
        }

        @Test
        void 최대_참여_인원이_1보다_작으면_POST_MAX_PARTICIPANTS_INVALID_예외가_발생한다() {
            User author = createUser(AUTHOR_ID);

            assertThatThrownBy(() -> Post.create(author, TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, 0, OPEN_CHAT_LINK))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_MAX_PARTICIPANTS_INVALID);
        }
    }

    @Nested
    class 게시글을_수정할_때 {

        @Test
        void update를_호출하면_제목_내용_썸네일_총가격_마감인원이_변경된다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);
            String newTitle = "수정된 햇반 24개입 공동구매";
            String newContent = "내용을 좀 바꿨습니다.";
            String newThumbnailUrl = "https://s3.url/hetbahn_new.jpg";
            Long newTotalPrice = 30000L;
            Integer newMaxParticipants = 5;

            post.update(newTitle, newContent, newThumbnailUrl, newTotalPrice, newMaxParticipants);

            assertThat(post.getTitle()).isEqualTo(newTitle);
            assertThat(post.getContent()).isEqualTo(newContent);
            assertThat(post.getThumbnailUrl()).isEqualTo(newThumbnailUrl);
            assertThat(post.getTotalPrice()).isEqualTo(newTotalPrice);
            assertThat(post.getMaxParticipants()).isEqualTo(newMaxParticipants);
        }

        @Test
        void 이미_마감된_게시글이면_POST_ALREADY_CLOSED_예외가_발생한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);
            post.close();

            assertThatThrownBy(() -> post.update("새 제목", "새 내용", "url", TOTAL_PRICE, 5))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_ALREADY_CLOSED);
        }

        @Test
        void 마감_인원이_현재_참여_인원보다_작으면_POST_MAX_PARTICIPANTS_INVALID_예외가_발생한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);
            post.increaseParticipants();
            post.increaseParticipants();

            assertThatThrownBy(() -> post.update("새 제목", "새 내용", "url", TOTAL_PRICE, 2))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_MAX_PARTICIPANTS_INVALID);
        }
    }

    @Nested
    class 게시글을_마감할_때 {

        @Test
        void close를_호출하면_status가_CLOSED가_된다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);

            post.close();

            assertThat(post.getStatus()).isEqualTo(PostStatus.CLOSED);
        }

        @Test
        void 이미_마감된_게시글에_다시_close를_호출하면_POST_ALREADY_CLOSED_예외가_발생한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);
            post.close();

            assertThatThrownBy(() -> post.close())
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_ALREADY_CLOSED);
        }
    }

    @Nested
    class 소유권을_검증할_때 {

        @Test
        void 작성자_본인이_호출하면_예외가_발생하지_않는다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);

            assertThatNoException().isThrownBy(() -> post.validateOwnedBy(AUTHOR_ID));
        }

        @Test
        void 다른_사용자가_호출하면_POST_FORBIDDEN_예외가_발생한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);
            Long otherUserId = 999L;

            assertThatThrownBy(() -> post.validateOwnedBy(otherUserId))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_FORBIDDEN);
        }
    }

    @Nested
    class 삭제_가능성을_검증할_때 {

        @Test
        void 작성자만_참여한_상태_currentParticipants_1이면_예외가_발생하지_않는다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);

            assertThatNoException().isThrownBy(post::validateDeletable);
        }

        @Test
        void 다른_참여자가_존재하면_POST_HAS_PARTICIPANTS_예외가_발생한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);
            post.increaseParticipants();

            assertThatThrownBy(post::validateDeletable)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_HAS_PARTICIPANTS);
        }
    }

    @Nested
    class 참여_인원을_증가시킬_때 {

        @Test
        void 마감_인원_미만이면_currentParticipants가_1_증가한다() {
            Post post =
                    Post.create(createUser(AUTHOR_ID), TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, 3, OPEN_CHAT_LINK);

            post.increaseParticipants();

            assertThat(post.getCurrentParticipants()).isEqualTo(2);
        }

        @Test
        void 이미_마감_인원에_도달했으면_POST_MAX_PARTICIPANTS_REACHED_예외가_발생한다() {
            Post post =
                    Post.create(createUser(AUTHOR_ID), TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, 2, OPEN_CHAT_LINK);
            post.increaseParticipants();

            assertThatThrownBy(post::increaseParticipants)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_MAX_PARTICIPANTS_REACHED);
        }

        @Test
        void 마감된_게시글이면_POST_ALREADY_CLOSED_예외가_발생한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);
            post.close();

            assertThatThrownBy(post::increaseParticipants)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_ALREADY_CLOSED);
        }
    }

    @Nested
    class 참여_인원을_감소시킬_때 {

        @Test
        void 마감_상태가_아니면_currentParticipants가_1_감소한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);
            post.increaseParticipants();

            post.decreaseParticipants();

            assertThat(post.getCurrentParticipants()).isEqualTo(1);
        }

        @Test
        void 마감된_게시글이면_POST_ALREADY_CLOSED_예외가_발생한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);
            post.increaseParticipants();
            post.close();

            assertThatThrownBy(post::decreaseParticipants)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_ALREADY_CLOSED);
        }

        @Test
        void 작성자만_남은_상태이면_POST_HAS_NO_PARTICIPANTS_TO_DECREASE_예외가_발생한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);

            assertThatThrownBy(post::decreaseParticipants)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_HAS_NO_PARTICIPANTS_TO_DECREASE);
        }
    }

    @Nested
    class 작성자_여부를_확인할_때 {

        @Test
        void 같은_userId면_true를_반환한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);

            assertThat(post.isAuthor(AUTHOR_ID)).isTrue();
        }

        @Test
        void 다른_userId면_false를_반환한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID),
                    TITLE,
                    CONTENT,
                    THUMBNAIL_URL,
                    TOTAL_PRICE,
                    MAX_PARTICIPANTS,
                    OPEN_CHAT_LINK);

            assertThat(post.isAuthor(999L)).isFalse();
        }
    }

    @Nested
    class 인당_가격을_계산할_때 {

        @Test
        void 총_가격을_최대_참여_인원으로_나눈_값을_반환한다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID), TITLE, CONTENT, THUMBNAIL_URL, 24000L, MAX_PARTICIPANTS, OPEN_CHAT_LINK);

            assertThat(post.getPricePerPerson()).isEqualTo(6000L);
        }

        @Test
        void 현재_참여_인원이_증가해도_인당_가격은_변하지_않는다() {
            Post post = Post.create(
                    createUser(AUTHOR_ID), TITLE, CONTENT, THUMBNAIL_URL, 24000L, MAX_PARTICIPANTS, OPEN_CHAT_LINK);
            post.increaseParticipants();
            post.increaseParticipants();

            assertThat(post.getPricePerPerson()).isEqualTo(6000L);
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
