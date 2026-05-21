package com.hongik.benppang.domain.user.domain;

import static com.hongik.benppang.constant.TestUserConstant.*;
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

        @Test
        void signup으로_생성하면_rejectReason은_null이다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            assertThat(user.getRejectReason()).isNull();
        }
    }

    @Nested
    class 닉네임을_변경할_때 {

        @Test
        void changeNickname을_호출하면_닉네임이_새_값으로_바뀐다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            String newNickname = "새로운닉네임";

            user.changeNickname(newNickname);

            assertThat(user.getNickname()).isEqualTo(newNickname);
        }
    }

    @Nested
    class 비밀번호를_변경할_때 {

        @Test
        void changePassword를_호출하면_password가_새로_전달된_인코딩_값으로_바뀐다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            String newEncodedPassword = "{bcrypt}new-encoded-password-value";

            user.changePassword(newEncodedPassword);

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

        @Test
        void 이전에_거절된_상태였다면_rejectReason이_null로_초기화된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            user.rejectVerification("호수가 보이지 않습니다.");

            user.approveVerification();

            assertThat(user.getVerificationStatus()).isEqualTo(VerificationStatus.APPROVED);
            assertThat(user.getRejectReason()).isNull();
        }
    }

    @Nested
    class 인증을_거절할_때 {

        @Test
        void rejectVerification을_호출하면_verificationStatus가_REJECTED가_된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            String reason = "호수 정보가 보이지 않습니다.";

            user.rejectVerification(reason);

            assertThat(user.getVerificationStatus()).isEqualTo(VerificationStatus.REJECTED);
        }

        @Test
        void rejectVerification을_호출하면_rejectReason이_전달된_사유로_저장된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            String reason = "호수 정보가 보이지 않습니다.";

            user.rejectVerification(reason);

            assertThat(user.getRejectReason()).isEqualTo(reason);
        }
    }
}
