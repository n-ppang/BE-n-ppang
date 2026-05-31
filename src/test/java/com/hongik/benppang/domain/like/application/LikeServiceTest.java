package com.hongik.benppang.domain.like.application;

import static com.hongik.benppang.config.constant.TestPostConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.like.dao.LikeRepository;
import com.hongik.benppang.domain.like.dto.response.LikeCreateResponse;
import com.hongik.benppang.domain.post.application.PostService;
import com.hongik.benppang.domain.post.dao.PostRepository;
import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.post.dto.request.PostCreateRequest;
import com.hongik.benppang.domain.post.dto.response.PostCreateResponse;
import com.hongik.benppang.domain.post.dto.response.PostListResponse;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class LikeServiceTest extends BaseIntegrationTest {

    @Autowired
    private LikeService likeService;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private PostService postService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Nested
    class 좋아요를_누를_때 {

        @Test
        void 정상_요청이면_좋아요가_저장되고_likeCount가_증가한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            User liker = saveOtherUserAndLogin();

            LikeCreateResponse response = likeService.like(created.postId());

            assertThat(response.likeId()).isNotNull();
            assertThat(likeRepository.existsByPost_IdAndUser_Id(created.postId(), liker.getId()))
                    .isTrue();
            Post post = postRepository.findById(created.postId()).orElseThrow();
            assertThat(post.getLikeCount()).isEqualTo(1);
        }

        @Test
        void 이미_좋아요한_사용자가_다시_누르면_LIKE_ALREADY_EXISTS_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();
            likeService.like(created.postId());

            assertThatThrownBy(() -> likeService.like(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(LIKE_ALREADY_EXISTS);
        }

        @Test
        void 존재하지_않는_postId면_POST_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();

            assertThatThrownBy(() -> likeService.like(9999L))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_NOT_FOUND);
        }

        @Test
        void 좋아요한_수는_게시글_목록의_likeCount에_반영된다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();
            likeService.like(created.postId());

            PostListResponse response = postService.getPosts(PageRequest.of(0, 20));

            assertThat(response.content()).hasSize(1);
            assertThat(response.content().get(0).likeCount()).isEqualTo(1);
        }
    }

    @Nested
    class 좋아요를_취소할_때 {

        @Test
        void 정상_요청이면_좋아요가_삭제되고_likeCount가_감소한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            User liker = saveOtherUserAndLogin();
            likeService.like(created.postId());

            likeService.unlike(created.postId());

            assertThat(likeRepository.existsByPost_IdAndUser_Id(created.postId(), liker.getId()))
                    .isFalse();
            Post post = postRepository.findById(created.postId()).orElseThrow();
            assertThat(post.getLikeCount()).isZero();
        }

        @Test
        void 좋아요하지_않은_사용자가_취소하면_LIKE_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();

            assertThatThrownBy(() -> likeService.unlike(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(LIKE_NOT_FOUND);
        }

        @Test
        void 존재하지_않는_postId면_POST_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();

            assertThatThrownBy(() -> likeService.unlike(9999L))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_NOT_FOUND);
        }
    }

    @Nested
    class 좋아요가_있는_게시글을_삭제할_때 {

        @Test
        void 게시글과_연관된_좋아요가_함께_삭제된다() {
            User author = saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            User liker = saveOtherUserAndLogin();
            likeService.like(created.postId());
            login(author);

            postService.deletePost(created.postId());

            assertThat(postRepository.findById(created.postId())).isEmpty();
            assertThat(likeRepository.existsByPost_IdAndUser_Id(created.postId(), liker.getId()))
                    .isFalse();
        }
    }

    @Nested
    class 동시에_좋아요_요청이_들어올_때 {

        @Test
        void 서로_다른_사용자의_동시_요청이_모두_정확히_집계된다() throws InterruptedException {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            int likerCount = 10;
            List<User> likers = new ArrayList<>();
            for (int i = 0; i < likerCount; i++) {
                likers.add(saveExtraUser(i));
            }
            ExecutorService executor = Executors.newFixedThreadPool(likerCount);
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(likerCount);
            AtomicInteger success = new AtomicInteger(0);

            for (User user : likers) {
                executor.submit(() -> {
                    try {
                        start.await();
                        login(user);
                        likeService.like(created.postId());
                        success.incrementAndGet();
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

            assertThat(success.get()).isEqualTo(likerCount);
            Post post = postRepository.findById(created.postId()).orElseThrow();
            assertThat(post.getLikeCount()).isEqualTo(likerCount);
        }
    }

    private PostCreateRequest createPostRequest() {
        return new PostCreateRequest(TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, MAX_PARTICIPANTS, OPEN_CHAT_LINK);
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

    private User saveExtraUser(int index) {
        String roomNumber = String.format("%d호", 500 + index);
        String studentId = String.format("C7%05d", index);
        String nickname = "좋아요유저-" + index;
        User user = User.signup(DORMITORY, roomNumber, studentId, "유저" + index, nickname, ENCODED_PASSWORD);
        return userRepository.save(user);
    }

    private void login(User user) {
        PrincipalDetails principal = PrincipalDetails.of(user.getId(), user.getRole(), user.getVerificationStatus());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
