package com.hongik.benppang.domain.participation.application;

import static com.hongik.benppang.config.constant.TestPostConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.participation.dao.ParticipationRepository;
import com.hongik.benppang.domain.participation.dto.response.ParticipationCreateResponse;
import com.hongik.benppang.domain.post.application.PostService;
import com.hongik.benppang.domain.post.dao.PostRepository;
import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.post.dto.request.PostCloseRequest;
import com.hongik.benppang.domain.post.dto.request.PostCreateRequest;
import com.hongik.benppang.domain.post.dto.response.PostCreateResponse;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class ParticipationServiceTest extends BaseIntegrationTest {

    @Autowired
    private ParticipationService participationService;

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private PostService postService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Nested
    class 공동구매에_참여할_때 {

        @Test
        void 정상_요청이면_참여_레코드가_생성되고_currentParticipants가_증가한다() {
            User author = saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            User participant = saveOtherUserAndLogin();

            ParticipationCreateResponse response = participationService.participate(created.postId());

            assertThat(response.participationId()).isNotNull();
            assertThat(participationRepository.existsByPost_IdAndUser_Id(created.postId(), participant.getId()))
                    .isTrue();
            Post post = postRepository.findById(created.postId()).orElseThrow();
            assertThat(post.getCurrentParticipants()).isEqualTo(2);
            assertThat(post.getAuthorId()).isEqualTo(author.getId());
        }

        @Test
        void 이미_참여한_사용자가_다시_요청하면_PARTICIPATION_ALREADY_EXISTS_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();
            participationService.participate(created.postId());

            assertThatThrownBy(() -> participationService.participate(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(PARTICIPATION_ALREADY_EXISTS);
        }

        @Test
        void 작성자가_참여를_요청하면_PARTICIPATION_ALREADY_EXISTS_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());

            assertThatThrownBy(() -> participationService.participate(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(PARTICIPATION_ALREADY_EXISTS);
        }

        @Test
        void 마감_인원에_도달한_게시글이면_POST_MAX_PARTICIPANTS_REACHED_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created =
                    postService.createPost(new PostCreateRequest(TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, 2));
            saveOtherUserAndLogin();
            participationService.participate(created.postId());
            User third = saveThirdUserAndLogin();

            assertThatThrownBy(() -> participationService.participate(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_MAX_PARTICIPANTS_REACHED);
            assertThat(participationRepository.existsByPost_IdAndUser_Id(created.postId(), third.getId()))
                    .isFalse();
        }

        @Test
        void 마감된_게시글이면_POST_ALREADY_CLOSED_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            postService.closePost(created.postId(), new PostCloseRequest(OPEN_CHAT_LINK));
            saveOtherUserAndLogin();

            assertThatThrownBy(() -> participationService.participate(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_ALREADY_CLOSED);
        }

        @Test
        void 존재하지_않는_postId면_POST_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();

            assertThatThrownBy(() -> participationService.participate(9999L))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_NOT_FOUND);
        }
    }

    @Nested
    class 동시에_참여_요청이_들어올_때 {

        @Test
        void 마감_인원을_넘는_참여는_허용되지_않는다() throws InterruptedException {
            int maxParticipants = 3;
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(
                    new PostCreateRequest(TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, maxParticipants));
            int requesterCount = 10;
            List<User> requesters = new ArrayList<>();
            for (int i = 0; i < requesterCount; i++) {
                requesters.add(saveExtraUser(i));
            }
            ExecutorService executor = Executors.newFixedThreadPool(requesterCount);
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(requesterCount);
            AtomicInteger success = new AtomicInteger(0);
            AtomicInteger conflict = new AtomicInteger(0);

            for (User user : requesters) {
                executor.submit(() -> {
                    try {
                        start.await();
                        login(user);
                        try {
                            participationService.participate(created.postId());
                            success.incrementAndGet();
                        } catch (CustomException e) {
                            conflict.incrementAndGet();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        SecurityContextHolder.clearContext();
                        done.countDown();
                    }
                });
            }
            start.countDown();
            done.await(10, TimeUnit.SECONDS);
            executor.shutdownNow();

            Post post = postRepository.findById(created.postId()).orElseThrow();
            assertThat(post.getCurrentParticipants()).isEqualTo(maxParticipants);
            assertThat(success.get()).isEqualTo(maxParticipants - 1);
            assertThat(conflict.get()).isEqualTo(requesterCount - (maxParticipants - 1));
        }
    }

    @Nested
    class 참여를_취소할_때 {

        @Test
        void 정상_요청이면_참여_레코드가_삭제되고_currentParticipants가_감소한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            User participant = saveOtherUserAndLogin();
            participationService.participate(created.postId());

            participationService.cancelParticipation(created.postId());

            assertThat(participationRepository.existsByPost_IdAndUser_Id(created.postId(), participant.getId()))
                    .isFalse();
            Post post = postRepository.findById(created.postId()).orElseThrow();
            assertThat(post.getCurrentParticipants()).isEqualTo(1);
        }

        @Test
        void 참여하지_않은_사용자가_취소를_요청하면_PARTICIPATION_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();

            assertThatThrownBy(() -> participationService.cancelParticipation(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(PARTICIPATION_NOT_FOUND);
        }

        @Test
        void 마감된_게시글이면_POST_ALREADY_CLOSED_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();
            participationService.participate(created.postId());
            loginAsAuthor();
            postService.closePost(created.postId(), new PostCloseRequest(OPEN_CHAT_LINK));
            loginAsOther();

            assertThatThrownBy(() -> participationService.cancelParticipation(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_ALREADY_CLOSED);
        }

        @Test
        void 존재하지_않는_postId면_POST_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();

            assertThatThrownBy(() -> participationService.cancelParticipation(9999L))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_NOT_FOUND);
        }
    }

    private PostCreateRequest createPostRequest() {
        return new PostCreateRequest(TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, MAX_PARTICIPANTS);
    }

    private User saveUserAndLogin() {
        User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
        User saved = userRepository.save(user);
        login(saved);
        return saved;
    }

    private User saveOtherUserAndLogin() {
        User user = User.signup(
                DORMITORY, OTHER_ROOM_NUMBER, OTHER_STUDENT_ID, OTHER_NAME, OTHER_NICKNAME, ENCODED_PASSWORD);
        User saved = userRepository.save(user);
        login(saved);
        return saved;
    }

    private User saveThirdUserAndLogin() {
        User user = User.signup(
                DORMITORY, THIRD_ROOM_NUMBER, THIRD_STUDENT_ID, THIRD_NAME, THIRD_NICKNAME, ENCODED_PASSWORD);
        User saved = userRepository.save(user);
        login(saved);
        return saved;
    }

    private User saveExtraUser(int index) {
        String roomNumber = String.format("%d호", 500 + index);
        String studentId = String.format("C5%05d", index);
        String nickname = "동시참여자-" + index;
        User user = User.signup(DORMITORY, roomNumber, studentId, "참여자" + index, nickname, ENCODED_PASSWORD);
        return userRepository.save(user);
    }

    private void loginAsAuthor() {
        User user = userRepository.findByStudentId(STUDENT_ID).orElseThrow();
        login(user);
    }

    private void loginAsOther() {
        User user = userRepository.findByStudentId(OTHER_STUDENT_ID).orElseThrow();
        login(user);
    }

    private void login(User user) {
        PrincipalDetails principal = PrincipalDetails.of(user.getId(), user.getRole(), user.getVerificationStatus());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
