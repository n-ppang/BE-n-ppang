package com.hongik.benppang.domain.user.domain;

import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class UserTest {

    @Nested
    class 회원가입할_때 {

        @Test
        void signup으로_생성하면_입력값이_보관된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            assertThat(user.getDormitory()).isEqualTo(DORMITORY);
            assertThat(user.getRoomNumber()).isEqualTo(ROOM_NUMBER);
            assertThat(user.getStudentId()).isEqualTo(STUDENT_ID);
            assertThat(user.getName()).isEqualTo(NAME);
            assertThat(user.getNickname()).isEqualTo(NICKNAME);
            assertThat(user.getPassword()).isEqualTo(ENCODED_PASSWORD);
        }

        @Test
        void signup으로_생성하면_role은_ROLE_USER로_초기화된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            assertThat(user.getRole()).isEqualTo(Role.ROLE_USER);
        }

        @Test
        void signup으로_생성하면_verificationStatus는_PENDING으로_초기화된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            assertThat(user.getVerificationStatus()).isEqualTo(VerificationStatus.PENDING);
        }
    }

    @Nested
    class 정보를_수정할_때 {

        @Test
        void update를_호출하면_nickname과_password가_전달된_값으로_바뀐다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            String newNickname = "새로운닉네임";
            String newEncodedPassword = "{bcrypt}new-encoded-password-value";

            user.update(newNickname, newEncodedPassword);

            assertThat(user.getNickname()).isEqualTo(newNickname);
            assertThat(user.getPassword()).isEqualTo(newEncodedPassword);
        }
    }

    @Nested
    class 인증을_승인할_때 {

        @Test
        void approveVerification을_호출하면_verificationStatus가_APPROVED가_된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            user.approveVerification();

            assertThat(user.getVerificationStatus()).isEqualTo(VerificationStatus.APPROVED);
        }
    }

    @Nested
    class 인증을_거절할_때 {

        @Test
        void rejectVerification을_호출하면_verificationStatus가_REJECTED가_된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            user.rejectVerification();

            assertThat(user.getVerificationStatus()).isEqualTo(VerificationStatus.REJECTED);
        }
    }
}
