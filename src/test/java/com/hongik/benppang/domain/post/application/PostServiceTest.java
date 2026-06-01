package com.hongik.benppang.domain.post.application;

import static com.hongik.benppang.config.constant.TestPostConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.participation.application.ParticipationService;
import com.hongik.benppang.domain.post.dao.PostRepository;
import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.post.domain.PostStatus;
import com.hongik.benppang.domain.post.dto.request.PostCreateRequest;
import com.hongik.benppang.domain.post.dto.request.PostUpdateRequest;
import com.hongik.benppang.domain.post.dto.response.PostCreateResponse;
import com.hongik.benppang.domain.post.dto.response.PostDetailResponse;
import com.hongik.benppang.domain.post.dto.response.PostListResponse;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class PostServiceTest extends BaseIntegrationTest {

    @Autowired
    private PostService postService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ParticipationService participationService;

    @Nested
    class 게시글을_생성할_때 {

        @Test
        void 정상_요청이면_게시글이_저장되고_postId가_반환된다() {
            User author = saveUserAndLogin();
            PostCreateRequest request = createRequest();

            PostCreateResponse response = postService.createPost(request);

            assertThat(response.postId()).isNotNull();
            Post saved = postRepository.findById(response.postId()).orElseThrow();
            assertThat(saved.getAuthorId()).isEqualTo(author.getId());
            assertThat(saved.getTitle()).isEqualTo(TITLE);
            assertThat(saved.getContent()).isEqualTo(CONTENT);
            assertThat(saved.getThumbnailUrl()).isEqualTo(THUMBNAIL_URL);
            assertThat(saved.getTotalPrice()).isEqualTo(TOTAL_PRICE);
            assertThat(saved.getMaxParticipants()).isEqualTo(MAX_PARTICIPANTS);
            assertThat(saved.getCurrentParticipants()).isEqualTo(1);
            assertThat(saved.getStatus()).isEqualTo(PostStatus.IN_PROGRESS);
            assertThat(saved.getOpenChatLink()).isEqualTo(OPEN_CHAT_LINK);
        }
    }

    @Nested
    class 게시글_목록을_조회할_때 {

        @Test
        void 페이지_정보에_맞춰_페이징된_결과가_반환된다() {
            saveUserAndLogin();
            for (int i = 0; i < 3; i++) {
                postService.createPost(createRequest());
            }
            Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "createdAt"));

            PostListResponse response = postService.getPosts(pageable);

            assertThat(response.totalElements()).isEqualTo(3L);
            assertThat(response.totalPages()).isEqualTo(2);
            assertThat(response.pageNumber()).isEqualTo(0);
            assertThat(response.content()).hasSize(2);
            assertThat(response.content().get(0).status()).isEqualTo(PostStatus.IN_PROGRESS.name());
        }

        @Test
        void 정렬_파라미터가_비정상이어도_오류없이_페이징_결과가_반환된다() {
            saveUserAndLogin();
            for (int i = 0; i < 3; i++) {
                postService.createPost(createRequest());
            }
            Pageable invalidSort = PageRequest.of(0, 2, Sort.by("[]"));

            PostListResponse response = postService.getPosts(invalidSort);

            assertThat(response.totalElements()).isEqualTo(3L);
            assertThat(response.totalPages()).isEqualTo(2);
            assertThat(response.content()).hasSize(2);
        }

        @Test
        void 마감된_게시글은_목록에서_제외된다() {
            saveUserAndLogin();
            PostCreateResponse open = postService.createPost(createRequest());
            PostCreateResponse closed = postService.createPost(createRequest());
            postService.closePost(closed.postId());
            Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));

            PostListResponse response = postService.getPosts(pageable);

            assertThat(response.totalElements()).isEqualTo(1L);
            assertThat(response.content()).hasSize(1);
            assertThat(response.content().get(0).postId()).isEqualTo(open.postId());
        }
    }

    @Nested
    class 게시글_상세를_조회할_때 {

        @Test
        void 존재하는_게시글이면_작성자_정보_포함해_반환된다() {
            User author = saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());

            PostDetailResponse response = postService.getPost(created.postId());

            assertThat(response.postId()).isEqualTo(created.postId());
            assertThat(response.title()).isEqualTo(TITLE);
            assertThat(response.content()).isEqualTo(CONTENT);
            assertThat(response.thumbnailUrl()).isEqualTo(THUMBNAIL_URL);
            assertThat(response.totalPrice()).isEqualTo(TOTAL_PRICE);
            assertThat(response.pricePerPerson()).isEqualTo(TOTAL_PRICE / MAX_PARTICIPANTS);
            assertThat(response.currentParticipants()).isEqualTo(1);
            assertThat(response.maxParticipants()).isEqualTo(MAX_PARTICIPANTS);
            assertThat(response.status()).isEqualTo(PostStatus.IN_PROGRESS.name());
            assertThat(response.openChatLink()).isEqualTo(OPEN_CHAT_LINK);
            assertThat(response.author().userId()).isEqualTo(author.getId());
            assertThat(response.author().nickname()).isEqualTo(NICKNAME);
            assertThat(response.author().roomNumber()).isEqualTo(ROOM_NUMBER);
            assertThat(response.createdAt()).isNotNull();
        }

        @Test
        void 작성자가_조회하면_isParticipate가_true다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());

            PostDetailResponse response = postService.getPost(created.postId());

            assertThat(response.isParticipate()).isTrue();
        }

        @Test
        void 참여한_사용자가_조회하면_isParticipate가_true다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());
            User participant = saveOtherUser();
            login(participant);
            participationService.participate(created.postId());

            PostDetailResponse response = postService.getPost(created.postId());

            assertThat(response.isParticipate()).isTrue();
        }

        @Test
        void 참여하지_않은_사용자가_조회하면_isParticipate가_false다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());
            User other = saveOtherUser();
            login(other);

            PostDetailResponse response = postService.getPost(created.postId());

            assertThat(response.isParticipate()).isFalse();
        }

        @Test
        void 비로그인_사용자가_조회하면_예외없이_isParticipate가_false다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());
            SecurityContextHolder.clearContext();

            PostDetailResponse response = postService.getPost(created.postId());

            assertThat(response.isParticipate()).isFalse();
        }

        @Test
        void 존재하지_않는_postId면_POST_NOT_FOUND_예외가_발생한다() {
            Long missingPostId = 9999L;

            assertThatThrownBy(() -> postService.getPost(missingPostId))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_NOT_FOUND);
        }
    }

    @Nested
    class 게시글을_수정할_때 {

        @Test
        void 작성자가_호출하면_제목_내용_썸네일_총가격_마감인원이_변경된다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());
            PostUpdateRequest update = new PostUpdateRequest("수정 제목", "수정 내용", "https://s3.url/new.jpg", 30000L, 5);

            postService.updatePost(created.postId(), update);

            Post updated = postRepository.findById(created.postId()).orElseThrow();
            assertThat(updated.getTitle()).isEqualTo("수정 제목");
            assertThat(updated.getContent()).isEqualTo("수정 내용");
            assertThat(updated.getThumbnailUrl()).isEqualTo("https://s3.url/new.jpg");
            assertThat(updated.getTotalPrice()).isEqualTo(30000L);
            assertThat(updated.getMaxParticipants()).isEqualTo(5);
        }

        @Test
        void 작성자가_아니면_POST_FORBIDDEN_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());
            User other = saveOtherUser();
            login(other);
            PostUpdateRequest update = new PostUpdateRequest("수정 제목", "수정 내용", "https://s3.url/new.jpg", 30000L, 5);

            assertThatThrownBy(() -> postService.updatePost(created.postId(), update))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_FORBIDDEN);
        }

        @Test
        void 존재하지_않는_postId면_POST_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();
            PostUpdateRequest update = new PostUpdateRequest("수정 제목", "수정 내용", "https://s3.url/new.jpg", 30000L, 5);

            assertThatThrownBy(() -> postService.updatePost(9999L, update))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_NOT_FOUND);
        }
    }

    @Nested
    class 게시글을_삭제할_때 {

        @Test
        void 작성자가_호출하면_게시글이_삭제된다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());

            postService.deletePost(created.postId());

            assertThat(postRepository.findById(created.postId())).isEmpty();
        }

        @Test
        void 작성자가_아니면_POST_FORBIDDEN_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());
            User other = saveOtherUser();
            login(other);

            assertThatThrownBy(() -> postService.deletePost(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_FORBIDDEN);
        }
    }

    @Nested
    class 게시글을_마감할_때 {

        @Test
        void 작성자가_호출하면_status가_CLOSED가_된다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());

            postService.closePost(created.postId());

            Post closed = postRepository.findById(created.postId()).orElseThrow();
            assertThat(closed.getStatus()).isEqualTo(PostStatus.CLOSED);
            assertThat(closed.getOpenChatLink()).isEqualTo(OPEN_CHAT_LINK);
        }

        @Test
        void 작성자가_아니면_POST_FORBIDDEN_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());
            User other = saveOtherUser();
            login(other);

            assertThatThrownBy(() -> postService.closePost(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_FORBIDDEN);
        }

        @Test
        void 이미_마감된_게시글이면_POST_ALREADY_CLOSED_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createRequest());
            postService.closePost(created.postId());

            assertThatThrownBy(() -> postService.closePost(created.postId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_ALREADY_CLOSED);
        }
    }

    private PostCreateRequest createRequest() {
        return new PostCreateRequest(TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, MAX_PARTICIPANTS, OPEN_CHAT_LINK);
    }

    private User saveUserAndLogin() {
        User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
        User saved = userRepository.save(user);
        login(saved);
        return saved;
    }

    private User saveOtherUser() {
        User user = User.signup(
                DORMITORY, OTHER_ROOM_NUMBER, OTHER_STUDENT_ID, OTHER_NAME, OTHER_NICKNAME, ENCODED_PASSWORD);
        return userRepository.save(user);
    }

    private void login(User user) {
        PrincipalDetails principal = PrincipalDetails.of(user.getId(), user.getRole(), user.getVerificationStatus());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
