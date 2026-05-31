package com.hongik.benppang.domain.verification.domain;

import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.config.constant.TestVerificationConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.global.exception.CustomException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class VerificationTest {

    @Nested
    class 인증_요청을_생성할_때 {

        @Test
        void create로_생성하면_상태가_PENDING이고_거절사유는_비어있다() {
            User user = createUser();

            Verification verification = Verification.create(user, VERIFICATION_IMAGE_URL);

            assertThat(verification.getUser()).isSameAs(user);
            assertThat(verification.getImageUrl()).isEqualTo(VERIFICATION_IMAGE_URL);
            assertThat(verification.getStatus()).isEqualTo(VerificationStatus.PENDING);
            assertThat(verification.getRejectReason()).isNull();
        }
    }

    @Nested
    class 인증_요청을_승인할_때 {

        @Test
        void 대기_중인_요청을_승인하면_상태가_APPROVED로_바뀐다() {
            Verification verification = Verification.create(createUser(), VERIFICATION_IMAGE_URL);

            verification.approve();

            assertThat(verification.getStatus()).isEqualTo(VerificationStatus.APPROVED);
        }

        @Test
        void 이미_처리된_요청을_승인하면_VERIFICATION_ALREADY_PROCESSED_예외가_발생한다() {
            Verification verification = Verification.create(createUser(), VERIFICATION_IMAGE_URL);
            verification.approve();

            assertThatThrownBy(verification::approve)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(VERIFICATION_ALREADY_PROCESSED);
        }
    }

    @Nested
    class 인증_요청을_거절할_때 {

        @Test
        void 대기_중인_요청을_거절하면_상태가_REJECTED로_바뀌고_거절사유가_저장된다() {
            Verification verification = Verification.create(createUser(), VERIFICATION_IMAGE_URL);

            verification.reject(REJECT_REASON);

            assertThat(verification.getStatus()).isEqualTo(VerificationStatus.REJECTED);
            assertThat(verification.getRejectReason()).isEqualTo(REJECT_REASON);
        }

        @Test
        void 이미_처리된_요청을_거절하면_VERIFICATION_ALREADY_PROCESSED_예외가_발생한다() {
            Verification verification = Verification.create(createUser(), VERIFICATION_IMAGE_URL);
            verification.reject(REJECT_REASON);

            assertThatThrownBy(() -> verification.reject(REJECT_REASON))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(VERIFICATION_ALREADY_PROCESSED);
        }
    }

    private static User createUser() {
        return User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
    }
}
