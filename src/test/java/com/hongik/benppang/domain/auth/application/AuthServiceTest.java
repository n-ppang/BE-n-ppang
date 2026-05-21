package com.hongik.benppang.domain.auth.application;

import static com.hongik.benppang.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.domain.auth.dto.request.AuthCheckNicknameRequest;
import com.hongik.benppang.domain.auth.dto.request.AuthCheckStudentIdRequest;
import com.hongik.benppang.domain.auth.dto.request.AuthLoginRequest;
import com.hongik.benppang.domain.auth.dto.request.AuthSignupRequest;
import com.hongik.benppang.domain.auth.dto.response.AuthCheckNicknameResponse;
import com.hongik.benppang.domain.auth.dto.response.AuthCheckStudentIdResponse;
import com.hongik.benppang.domain.auth.dto.response.AuthLoginResponse;
import com.hongik.benppang.domain.auth.dto.response.AuthSignupResponse;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.jwt.JwtProperty;
import com.hongik.benppang.global.exception.CustomException;
import com.hongik.benppang.helper.BaseIntegrationTest;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest extends BaseIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtProperty jwtProperty;

    @Nested
    class 회원가입할_때 {

        @Test
        void 정상_정보를_입력하면_사용자가_저장되고_userId와_accessToken이_반환된다() {
            AuthSignupRequest request = signupRequest();

            AuthSignupResponse response = authService.signup(request);

            assertThat(response.userId()).isNotNull();
            assertThat(response.accessToken()).isNotBlank();
            User saved = userRepository.findById(response.userId()).orElseThrow();
            assertThat(saved.getStudentId()).isEqualTo(STUDENT_ID);
            assertThat(saved.getNickname()).isEqualTo(NICKNAME);
        }

        @Test
        void 비밀번호는_평문이_아닌_암호화된_값으로_저장된다() {
            AuthSignupRequest request = signupRequest();

            AuthSignupResponse response = authService.signup(request);

            User saved = userRepository.findById(response.userId()).orElseThrow();
            assertThat(saved.getPassword()).isNotEqualTo(PLAIN_PASSWORD);
            assertThat(passwordEncoder.matches(PLAIN_PASSWORD, saved.getPassword()))
                    .isTrue();
        }

        @Test
        void 이미_존재하는_학번이면_USER_STUDENT_ID_DUPLICATED_예외가_발생한다() {
            authService.signup(signupRequest());
            AuthSignupRequest duplicateStudentId =
                    new AuthSignupRequest(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, "다른닉네임", PLAIN_PASSWORD);

            assertThatThrownBy(() -> authService.signup(duplicateStudentId))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(USER_STUDENT_ID_DUPLICATED);
        }

        @Test
        void 이미_존재하는_닉네임이면_USER_NICKNAME_DUPLICATED_예외가_발생한다() {
            authService.signup(signupRequest());
            AuthSignupRequest duplicateNickname =
                    new AuthSignupRequest(DORMITORY, ROOM_NUMBER, "C999999", NAME, NICKNAME, PLAIN_PASSWORD);

            assertThatThrownBy(() -> authService.signup(duplicateNickname))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(USER_NICKNAME_DUPLICATED);
        }

        @Test
        void 동시성으로_unique_제약을_위반하면_DataIntegrityViolationException이_전파되어_핸들러가_409로_매핑한다() {
            authService.signup(signupRequest());
            User duplicateUser = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, "다른닉네임", ENCODED_PASSWORD);

            assertThatThrownBy(() -> userRepository.saveAndFlush(duplicateUser))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Nested
    class 학번_중복을_검증할_때 {

        @Test
        void 사용중인_학번이면_isAvailable이_false다() {
            authService.signup(signupRequest());

            AuthCheckStudentIdResponse response = authService.checkStudentId(new AuthCheckStudentIdRequest(STUDENT_ID));

            assertThat(response.isAvailable()).isFalse();
        }

        @Test
        void 사용중이_아닌_학번이면_isAvailable이_true다() {
            AuthCheckStudentIdResponse response = authService.checkStudentId(new AuthCheckStudentIdRequest(STUDENT_ID));

            assertThat(response.isAvailable()).isTrue();
        }
    }

    @Nested
    class 닉네임_중복을_검증할_때 {

        @Test
        void 사용중인_닉네임이면_isAvailable이_false다() {
            authService.signup(signupRequest());

            AuthCheckNicknameResponse response = authService.checkNickname(new AuthCheckNicknameRequest(NICKNAME));

            assertThat(response.isAvailable()).isFalse();
        }

        @Test
        void 사용중이_아닌_닉네임이면_isAvailable이_true다() {
            AuthCheckNicknameResponse response = authService.checkNickname(new AuthCheckNicknameRequest(NICKNAME));

            assertThat(response.isAvailable()).isTrue();
        }
    }

    @Nested
    class 로그인할_때 {

        @Test
        void 학번과_비밀번호가_일치하면_accessToken이_발급된다() {
            AuthSignupResponse signed = authService.signup(signupRequest());

            AuthLoginResponse response = authService.login(new AuthLoginRequest(STUDENT_ID, PLAIN_PASSWORD));

            assertThat(response.accessToken()).isNotBlank();
            Claims claims = parseClaims(response.accessToken());
            assertThat(claims.getSubject()).isEqualTo(signed.userId().toString());
            assertThat(claims.get("role", String.class)).isEqualTo("ROLE_USER");
        }

        @Test
        void 존재하지_않는_학번이면_USER_NOT_FOUND_예외가_발생한다() {
            assertThatThrownBy(() -> authService.login(new AuthLoginRequest("C000000", PLAIN_PASSWORD)))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(USER_NOT_FOUND);
        }

        @Test
        void 비밀번호가_틀리면_AUTH_INVALID_PASSWORD_예외가_발생한다() {
            authService.signup(signupRequest());

            assertThatThrownBy(() -> authService.login(new AuthLoginRequest(STUDENT_ID, "wrongPassword!")))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_PASSWORD);
        }
    }

    private AuthSignupRequest signupRequest() {
        return new AuthSignupRequest(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, PLAIN_PASSWORD);
    }

    private Claims parseClaims(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtProperty.getSecret().getBytes(StandardCharsets.UTF_8));
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
