package com.hongik.benppang.domain.user.application;

import static com.hongik.benppang.config.constant.TestPostConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.auth.application.AuthService;
import com.hongik.benppang.domain.auth.dto.request.AuthSignupRequest;
import com.hongik.benppang.domain.auth.dto.response.AuthSignupResponse;
import com.hongik.benppang.domain.participation.application.ParticipationService;
import com.hongik.benppang.domain.post.application.PostService;
import com.hongik.benppang.domain.post.dto.request.PostCreateRequest;
import com.hongik.benppang.domain.post.dto.response.PostCreateResponse;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.domain.user.dto.request.UserUpdateRequest;
import com.hongik.benppang.domain.user.dto.response.UserMeResponse;
import com.hongik.benppang.domain.user.dto.response.UserPostSummaryResponse;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTest extends BaseIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostService postService;

    @Autowired
    private ParticipationService participationService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Nested
    class 내_정보를_조회할_때 {

        @Test
        void 현재_로그인한_사용자의_정보가_반환된다() {
            signupAndLogin(defaultSignup());

            UserMeResponse response = userService.getMe();

            assertThat(response.studentId()).isEqualTo(STUDENT_ID);
            assertThat(response.name()).isEqualTo(NAME);
            assertThat(response.nickname()).isEqualTo(NICKNAME);
            assertThat(response.dormitory()).isEqualTo(DORMITORY);
            assertThat(response.roomNumber()).isEqualTo(ROOM_NUMBER);
            assertThat(response.role()).isEqualTo("ROLE_USER");
            assertThat(response.verificationStatus()).isEqualTo("PENDING");
        }
    }

    @Nested
    class 내_정보를_수정할_때 {

        @Test
        void 닉네임과_비밀번호를_변경하면_반영된다() {
            User user = signupAndLogin(defaultSignup());
            String newNickname = "변경된닉네임";
            String newPassword = "newSecurePassword123!";

            userService.updateMe(new UserUpdateRequest(newNickname, PLAIN_PASSWORD, newPassword));

            User updated = userRepository.findById(user.getId()).orElseThrow();
            assertThat(updated.getNickname()).isEqualTo(newNickname);
            assertThat(passwordEncoder.matches(newPassword, updated.getPassword()))
                    .isTrue();
        }

        @Test
        void 현재_비밀번호가_틀리면_AUTH_INVALID_PASSWORD_예외가_발생한다() {
            signupAndLogin(defaultSignup());

            assertThatThrownBy(() -> userService.updateMe(
                            new UserUpdateRequest("변경된닉네임", "wrongPassword!", "newSecurePassword123!")))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_PASSWORD);
        }

        @Test
        void 변경할_닉네임이_이미_사용중이면_USER_NICKNAME_DUPLICATED_예외가_발생한다() {
            authService.signup(defaultSignup());
            signupAndLogin(otherSignup());

            assertThatThrownBy(() -> userService.updateMe(new UserUpdateRequest(NICKNAME, PLAIN_PASSWORD, null)))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(USER_NICKNAME_DUPLICATED);
        }

        @Test
        void newPassword가_없으면_비밀번호는_변경되지_않는다() {
            User user = signupAndLogin(defaultSignup());

            userService.updateMe(new UserUpdateRequest("변경된닉네임", PLAIN_PASSWORD, null));

            User updated = userRepository.findById(user.getId()).orElseThrow();
            assertThat(updated.getNickname()).isEqualTo("변경된닉네임");
            assertThat(passwordEncoder.matches(PLAIN_PASSWORD, updated.getPassword()))
                    .isTrue();
        }

        @Test
        void nickname이_없으면_닉네임은_변경되지_않는다() {
            User user = signupAndLogin(defaultSignup());
            String newPassword = "newSecurePassword123!";

            userService.updateMe(new UserUpdateRequest(null, PLAIN_PASSWORD, newPassword));

            User updated = userRepository.findById(user.getId()).orElseThrow();
            assertThat(updated.getNickname()).isEqualTo(NICKNAME);
            assertThat(passwordEncoder.matches(newPassword, updated.getPassword()))
                    .isTrue();
        }

        @Test
        void 본인의_기존_닉네임을_그대로_보내도_예외가_발생하지_않는다() {
            User user = signupAndLogin(defaultSignup());

            userService.updateMe(new UserUpdateRequest(NICKNAME, PLAIN_PASSWORD, null));

            User updated = userRepository.findById(user.getId()).orElseThrow();
            assertThat(updated.getNickname()).isEqualTo(NICKNAME);
        }
    }

    @Nested
    class 내가_작성한_게시글_목록을_조회할_때 {

        @Test
        void 작성한_게시글들이_반환된다() {
            signupAndLogin(defaultSignup());
            PostCreateResponse first = postService.createPost(createPostRequest());
            PostCreateResponse second = postService.createPost(createPostRequest());

            List<UserPostSummaryResponse> response = userService.getMyPosts();

            assertThat(response).hasSize(2);
            assertThat(response)
                    .extracting(UserPostSummaryResponse::postId)
                    .containsExactlyInAnyOrder(first.postId(), second.postId());
            assertThat(response).allSatisfy(item -> {
                assertThat(item.totalPrice()).isEqualTo(TOTAL_PRICE);
                assertThat(item.pricePerPerson()).isEqualTo(TOTAL_PRICE / MAX_PARTICIPANTS);
            });
        }

        @Test
        void 작성한_게시글이_없으면_빈_목록이_반환된다() {
            signupAndLogin(defaultSignup());

            assertThat(userService.getMyPosts()).isEmpty();
        }

        @Test
        void 다른_사용자가_작성한_게시글은_포함되지_않는다() {
            signupAndLogin(defaultSignup());
            postService.createPost(createPostRequest());
            signupAndLogin(otherSignup());

            assertThat(userService.getMyPosts()).isEmpty();
        }
    }

    @Nested
    class 내가_참여한_게시글_목록을_조회할_때 {

        @Test
        void 참여한_게시글이_반환된다() {
            signupAndLogin(defaultSignup());
            PostCreateResponse created = postService.createPost(createPostRequest());
            signupAndLogin(otherSignup());
            participationService.participate(created.postId());

            List<UserPostSummaryResponse> response = userService.getMyParticipations();

            assertThat(response).hasSize(1);
            UserPostSummaryResponse item = response.get(0);
            assertThat(item.postId()).isEqualTo(created.postId());
            assertThat(item.totalPrice()).isEqualTo(TOTAL_PRICE);
            assertThat(item.currentParticipants()).isEqualTo(2);
            assertThat(item.pricePerPerson()).isEqualTo(TOTAL_PRICE / MAX_PARTICIPANTS);
        }

        @Test
        void 작성만_한_게시글은_참여_목록에_포함되지_않는다() {
            signupAndLogin(defaultSignup());
            postService.createPost(createPostRequest());

            assertThat(userService.getMyParticipations()).isEmpty();
        }
    }

    private AuthSignupRequest defaultSignup() {
        return new AuthSignupRequest(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, PLAIN_PASSWORD);
    }

    private AuthSignupRequest otherSignup() {
        return new AuthSignupRequest(
                DORMITORY, OTHER_ROOM_NUMBER, OTHER_STUDENT_ID, OTHER_NAME, OTHER_NICKNAME, PLAIN_PASSWORD);
    }

    private PostCreateRequest createPostRequest() {
        return new PostCreateRequest(TITLE, CONTENT, THUMBNAIL_URL, TOTAL_PRICE, MAX_PARTICIPANTS, OPEN_CHAT_LINK);
    }

    private User signupAndLogin(AuthSignupRequest request) {
        AuthSignupResponse response = authService.signup(request);
        User user = userRepository.findById(response.userId()).orElseThrow();
        login(user);
        return user;
    }

    private void login(User user) {
        PrincipalDetails principal = PrincipalDetails.of(user.getId(), user.getRole(), user.getVerificationStatus());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
