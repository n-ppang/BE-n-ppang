package com.hongik.benppang.domain.comment.application;

import static com.hongik.benppang.config.constant.TestCommentConstant.*;
import static com.hongik.benppang.config.constant.TestPostConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.comment.dao.CommentRepository;
import com.hongik.benppang.domain.comment.domain.Comment;
import com.hongik.benppang.domain.comment.dto.request.CommentCreateRequest;
import com.hongik.benppang.domain.comment.dto.response.CommentCreateResponse;
import com.hongik.benppang.domain.comment.dto.response.CommentListResponse;
import com.hongik.benppang.domain.post.application.PostService;
import com.hongik.benppang.domain.post.dto.request.PostCreateRequest;
import com.hongik.benppang.domain.post.dto.response.PostCreateResponse;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class CommentServiceTest extends BaseIntegrationTest {

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostService postService;

    @Autowired
    private UserRepository userRepository;

    @Nested
    class 댓글을_작성할_때 {

        @Test
        void 정상_요청이면_댓글이_저장된다() {
            User author = saveUserAndLogin();
            PostCreateResponse post = postService.createPost(createPostRequest());
            User commenter = saveOtherUserAndLogin();

            CommentCreateResponse response =
                    commentService.createComment(post.postId(), new CommentCreateRequest(COMMENT_CONTENT, null));

            assertThat(response.commentId()).isNotNull();
            Comment saved = commentRepository.findById(response.commentId()).orElseThrow();
            assertThat(saved.getContent()).isEqualTo(COMMENT_CONTENT);
            assertThat(saved.getAuthor().getId()).isEqualTo(commenter.getId());
            assertThat(saved.getTaggedUser()).isNull();
        }

        @Test
        void 태그한_사용자를_포함하면_taggedUser가_저장된다() {
            User author = saveUserAndLogin();
            PostCreateResponse post = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();

            CommentCreateResponse response = commentService.createComment(
                    post.postId(), new CommentCreateRequest(TAGGED_COMMENT_CONTENT, author.getId()));

            Comment saved = commentRepository.findById(response.commentId()).orElseThrow();
            assertThat(saved.getTaggedUser()).isNotNull();
            assertThat(saved.getTaggedUser().getId()).isEqualTo(author.getId());
        }

        @Test
        void 존재하지_않는_postId면_POST_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();

            assertThatThrownBy(
                            () -> commentService.createComment(9999L, new CommentCreateRequest(COMMENT_CONTENT, null)))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_NOT_FOUND);
        }

        @Test
        void 존재하지_않는_taggedUserId면_USER_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse post = postService.createPost(createPostRequest());

            assertThatThrownBy(() -> commentService.createComment(
                            post.postId(), new CommentCreateRequest(COMMENT_CONTENT, 9999L)))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(USER_NOT_FOUND);
        }
    }

    @Nested
    class 댓글_목록을_조회할_때 {

        @Test
        void 게시글의_댓글들이_작성순으로_반환된다() {
            User author = saveUserAndLogin();
            PostCreateResponse post = postService.createPost(createPostRequest());
            User commenter = saveOtherUserAndLogin();
            CommentCreateResponse first =
                    commentService.createComment(post.postId(), new CommentCreateRequest(COMMENT_CONTENT, null));
            loginAsAuthor();
            CommentCreateResponse second = commentService.createComment(
                    post.postId(), new CommentCreateRequest(TAGGED_COMMENT_CONTENT, commenter.getId()));

            List<CommentListResponse> response = commentService.getComments(post.postId());

            assertThat(response).hasSize(2);
            assertThat(response)
                    .extracting(CommentListResponse::commentId)
                    .containsExactly(first.commentId(), second.commentId());
            assertThat(response.get(0).author().nickname()).isEqualTo(OTHER_NICKNAME);
            assertThat(response.get(0).taggedUser()).isNull();
            assertThat(response.get(1).author().nickname()).isEqualTo(NICKNAME);
            assertThat(response.get(1).taggedUser().nickname()).isEqualTo(OTHER_NICKNAME);
        }

        @Test
        void 댓글이_없으면_빈_목록이_반환된다() {
            saveUserAndLogin();
            PostCreateResponse post = postService.createPost(createPostRequest());

            assertThat(commentService.getComments(post.postId())).isEmpty();
        }

        @Test
        void 존재하지_않는_postId면_POST_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();

            assertThatThrownBy(() -> commentService.getComments(9999L))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(POST_NOT_FOUND);
        }
    }

    @Nested
    class 댓글을_삭제할_때 {

        @Test
        void 작성자_본인이_요청하면_댓글이_삭제된다() {
            saveUserAndLogin();
            PostCreateResponse post = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();
            CommentCreateResponse created =
                    commentService.createComment(post.postId(), new CommentCreateRequest(COMMENT_CONTENT, null));

            commentService.deleteComment(post.postId(), created.commentId());

            assertThat(commentRepository.findById(created.commentId())).isEmpty();
        }

        @Test
        void 작성자가_아니면_COMMENT_FORBIDDEN_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse post = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();
            CommentCreateResponse created =
                    commentService.createComment(post.postId(), new CommentCreateRequest(COMMENT_CONTENT, null));
            loginAsAuthor();

            assertThatThrownBy(() -> commentService.deleteComment(post.postId(), created.commentId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(COMMENT_FORBIDDEN);
        }

        @Test
        void 존재하지_않는_commentId면_COMMENT_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();
            PostCreateResponse post = postService.createPost(createPostRequest());

            assertThatThrownBy(() -> commentService.deleteComment(post.postId(), 9999L))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(COMMENT_NOT_FOUND);
        }
    }

    @Nested
    class 댓글이_있는_게시글을_삭제할_때 {

        @Test
        void 게시글과_연관된_댓글이_함께_삭제된다() {
            saveUserAndLogin();
            PostCreateResponse created = postService.createPost(createPostRequest());
            saveOtherUserAndLogin();
            commentService.createComment(created.postId(), new CommentCreateRequest(COMMENT_CONTENT, null));
            loginAsAuthor();

            postService.deletePost(created.postId());

            assertThat(commentRepository.findAllByPostIdFetch(created.postId())).isEmpty();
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

    private void loginAsAuthor() {
        User user = userRepository.findByStudentId(STUDENT_ID).orElseThrow();
        login(user);
    }

    private void login(User user) {
        PrincipalDetails principal = PrincipalDetails.of(user.getId(), user.getRole(), user.getVerificationStatus());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
