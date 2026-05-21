package com.hongik.benppang.domain.user.domain;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class UserTest {

    private static final String DORMITORY = "제2기숙사";
    private static final String ROOM_NUMBER = "101호";
    private static final String STUDENT_ID = "C123456";
    private static final String NAME = "홍길동";
    private static final String NICKNAME = "길동쓰";
    private static final String ENCODED_PASSWORD = "{bcrypt}encoded-password-value";

    @Nested
    @DisplayName("회원가입할 때")
    class Signup {

        @Test
        @DisplayName("User.signup 으로 생성하면 입력한 값이 그대로 보관된다")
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
        @DisplayName("User.signup 으로 생성하면 role 은 ROLE_USER 로 초기화된다")
        void signup으로_생성하면_role은_ROLE_USER다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            assertThat(user.getRole()).isEqualTo(Role.ROLE_USER);
        }

        @Test
        @DisplayName("User.signup 으로 생성하면 verificationStatus 는 PENDING 으로 초기화된다")
        void signup으로_생성하면_verificationStatus는_PENDING이다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            assertThat(user.getVerificationStatus()).isEqualTo(VerificationStatus.PENDING);
        }

        @Test
        @DisplayName("User.signup 으로 생성하면 rejectReason 은 null 이다")
        void signup으로_생성하면_rejectReason은_null이다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            assertThat(user.getRejectReason()).isNull();
        }
    }

    @Nested
    @DisplayName("닉네임을 변경할 때")
    class ChangeNickname {

        @Test
        @DisplayName("changeNickname 을 호출하면 닉네임이 새 값으로 바뀐다")
        void changeNickname을_호출하면_닉네임이_바뀐다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            String newNickname = "새로운닉네임";

            user.changeNickname(newNickname);

            assertThat(user.getNickname()).isEqualTo(newNickname);
        }
    }

    @Nested
    @DisplayName("비밀번호를 변경할 때")
    class ChangePassword {

        @Test
        @DisplayName("changePassword 를 호출하면 password 가 새로 전달된 인코딩 값으로 바뀐다")
        void changePassword를_호출하면_password가_바뀐다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            String newEncodedPassword = "{bcrypt}new-encoded-password-value";

            user.changePassword(newEncodedPassword);

            assertThat(user.getPassword()).isEqualTo(newEncodedPassword);
        }
    }

    @Nested
    @DisplayName("인증을 승인할 때")
    class ApproveVerification {

        @Test
        @DisplayName("approveVerification 을 호출하면 verificationStatus 가 APPROVED 가 된다")
        void approveVerification을_호출하면_상태가_APPROVED가_된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);

            user.approveVerification();

            assertThat(user.getVerificationStatus()).isEqualTo(VerificationStatus.APPROVED);
        }

        @Test
        @DisplayName("이전에 거절된 상태였다면 rejectReason 이 null 로 초기화된다")
        void 이전에_거절된_상태였다면_rejectReason이_초기화된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            user.rejectVerification("호수가 보이지 않습니다.");

            user.approveVerification();

            assertThat(user.getVerificationStatus()).isEqualTo(VerificationStatus.APPROVED);
            assertThat(user.getRejectReason()).isNull();
        }
    }

    @Nested
    @DisplayName("인증을 거절할 때")
    class RejectVerification {

        @Test
        @DisplayName("rejectVerification(reason) 을 호출하면 verificationStatus 가 REJECTED 가 된다")
        void rejectVerification을_호출하면_상태가_REJECTED가_된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            String reason = "호수 정보가 보이지 않습니다.";

            user.rejectVerification(reason);

            assertThat(user.getVerificationStatus()).isEqualTo(VerificationStatus.REJECTED);
        }

        @Test
        @DisplayName("rejectVerification(reason) 을 호출하면 rejectReason 이 전달된 사유로 저장된다")
        void rejectVerification을_호출하면_rejectReason이_저장된다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            String reason = "호수 정보가 보이지 않습니다.";

            user.rejectVerification(reason);

            assertThat(user.getRejectReason()).isEqualTo(reason);
        }
    }
}
