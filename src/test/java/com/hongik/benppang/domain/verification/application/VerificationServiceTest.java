package com.hongik.benppang.domain.verification.application;

import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.config.constant.TestVerificationConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.domain.verification.dao.VerificationRepository;
import com.hongik.benppang.domain.verification.domain.Verification;
import com.hongik.benppang.domain.verification.dto.request.VerificationCreateRequest;
import com.hongik.benppang.domain.verification.dto.request.VerificationRejectRequest;
import com.hongik.benppang.domain.verification.dto.response.VerificationCreateResponse;
import com.hongik.benppang.domain.verification.dto.response.VerificationListResponse;
import com.hongik.benppang.global.exception.CustomException;
import java.util.Comparator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

class VerificationServiceTest extends BaseIntegrationTest {

    @Autowired
    private VerificationService verificationService;

    @Autowired
    private VerificationRepository verificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Nested
    class 인증_요청을_생성할_때 {

        @Test
        void 정상_요청이면_PENDING_상태의_인증_요청이_생성된다() {
            User user = saveUser();

            VerificationCreateResponse response = verificationService.createVerification(
                    user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));

            assertThat(response.verificationId()).isNotNull();
            Verification verification =
                    verificationRepository.findById(response.verificationId()).orElseThrow();
            assertThat(verification.getStatus()).isEqualTo(VerificationStatus.PENDING);
            assertThat(verification.getImageUrl()).isEqualTo(VERIFICATION_IMAGE_URL);
        }

        @Test
        void 이미_대기_중인_요청이_있으면_VERIFICATION_ALREADY_REQUESTED_예외가_발생한다() {
            User user = saveUser();
            verificationService.createVerification(user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));

            assertThatThrownBy(() -> verificationService.createVerification(
                            user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL)))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(VERIFICATION_ALREADY_REQUESTED);
        }

        @Test
        void 이미_인증이_완료된_사용자면_VERIFICATION_ALREADY_APPROVED_예외가_발생한다() {
            User user = saveUser();
            VerificationCreateResponse created = verificationService.createVerification(
                    user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));
            verificationService.approveVerification(created.verificationId());

            assertThatThrownBy(() -> verificationService.createVerification(
                            user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL)))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(VERIFICATION_ALREADY_APPROVED);
            assertThat(userRepository.findById(user.getId()).orElseThrow().getVerificationStatus())
                    .isEqualTo(VerificationStatus.APPROVED);
        }

        @Test
        void 거절된_사용자가_재요청하면_새_요청이_생성되고_사용자_상태가_PENDING으로_돌아간다() {
            User user = saveUser();
            VerificationCreateResponse first = verificationService.createVerification(
                    user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));
            verificationService.rejectVerification(
                    first.verificationId(), new VerificationRejectRequest(REJECT_REASON));

            VerificationCreateResponse second = verificationService.createVerification(
                    user.getId(), new VerificationCreateRequest(OTHER_VERIFICATION_IMAGE_URL));

            assertThat(second.verificationId()).isNotEqualTo(first.verificationId());
            assertThat(verificationRepository
                            .findById(second.verificationId())
                            .orElseThrow()
                            .getStatus())
                    .isEqualTo(VerificationStatus.PENDING);
            assertThat(userRepository.findById(user.getId()).orElseThrow().getVerificationStatus())
                    .isEqualTo(VerificationStatus.PENDING);
        }
    }

    @Nested
    class 동시에_인증_요청이_들어올_때 {

        @Test
        void 같은_사용자의_동시_요청에도_PENDING_레코드는_하나만_생성된다() throws InterruptedException {
            User user = saveUser();
            int requestCount = 10;
            ExecutorService executor = Executors.newFixedThreadPool(requestCount);
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(requestCount);
            AtomicInteger success = new AtomicInteger(0);
            AtomicInteger conflict = new AtomicInteger(0);

            for (int i = 0; i < requestCount; i++) {
                executor.submit(() -> {
                    try {
                        start.await();
                        try {
                            verificationService.createVerification(
                                    user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));
                            success.incrementAndGet();
                        } catch (CustomException e) {
                            conflict.incrementAndGet();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        done.countDown();
                    }
                });
            }
            start.countDown();
            done.await(10, TimeUnit.SECONDS);
            executor.shutdownNow();

            assertThat(success.get()).isEqualTo(1);
            assertThat(conflict.get()).isEqualTo(requestCount - 1);
            assertThat(verificationRepository.existsByUser_IdAndStatus(user.getId(), VerificationStatus.PENDING))
                    .isTrue();
        }
    }

    @Nested
    class 인증_요청을_승인할_때 {

        @Test
        void 정상_요청이면_인증_요청과_사용자_상태가_모두_APPROVED로_바뀐다() {
            User user = saveUser();
            VerificationCreateResponse created = verificationService.createVerification(
                    user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));

            verificationService.approveVerification(created.verificationId());

            assertThat(verificationRepository
                            .findById(created.verificationId())
                            .orElseThrow()
                            .getStatus())
                    .isEqualTo(VerificationStatus.APPROVED);
            assertThat(userRepository.findById(user.getId()).orElseThrow().getVerificationStatus())
                    .isEqualTo(VerificationStatus.APPROVED);
        }

        @Test
        void 존재하지_않는_verificationId면_VERIFICATION_NOT_FOUND_예외가_발생한다() {
            assertThatThrownBy(() -> verificationService.approveVerification(9999L))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(VERIFICATION_NOT_FOUND);
        }

        @Test
        void 이미_처리된_요청을_승인하면_VERIFICATION_ALREADY_PROCESSED_예외가_발생한다() {
            User user = saveUser();
            VerificationCreateResponse created = verificationService.createVerification(
                    user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));
            verificationService.approveVerification(created.verificationId());

            assertThatThrownBy(() -> verificationService.approveVerification(created.verificationId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(VERIFICATION_ALREADY_PROCESSED);
        }
    }

    @Nested
    class 인증_요청을_거절할_때 {

        @Test
        void 정상_요청이면_인증_요청은_REJECTED가_되고_거절사유가_저장되며_사용자_상태도_REJECTED로_바뀐다() {
            User user = saveUser();
            VerificationCreateResponse created = verificationService.createVerification(
                    user.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));

            verificationService.rejectVerification(
                    created.verificationId(), new VerificationRejectRequest(REJECT_REASON));

            Verification verification =
                    verificationRepository.findById(created.verificationId()).orElseThrow();
            assertThat(verification.getStatus()).isEqualTo(VerificationStatus.REJECTED);
            assertThat(verification.getRejectReason()).isEqualTo(REJECT_REASON);
            assertThat(userRepository.findById(user.getId()).orElseThrow().getVerificationStatus())
                    .isEqualTo(VerificationStatus.REJECTED);
        }

        @Test
        void 존재하지_않는_verificationId면_VERIFICATION_NOT_FOUND_예외가_발생한다() {
            assertThatThrownBy(() ->
                            verificationService.rejectVerification(9999L, new VerificationRejectRequest(REJECT_REASON)))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(VERIFICATION_NOT_FOUND);
        }
    }

    @Nested
    class 인증_요청_목록을_조회할_때 {

        @Test
        void status_없이_조회하면_전체_요청이_반환된다() {
            User first = saveUser();
            User second = saveOtherUser();
            VerificationCreateResponse firstCreated = verificationService.createVerification(
                    first.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));
            VerificationCreateResponse secondCreated = verificationService.createVerification(
                    second.getId(), new VerificationCreateRequest(OTHER_VERIFICATION_IMAGE_URL));

            VerificationListResponse response = verificationService.getVerifications(null, PageRequest.of(0, 20));

            assertThat(response.totalElements()).isEqualTo(2L);
            assertThat(response.content())
                    .extracting(VerificationListResponse.Item::verificationId)
                    .containsExactlyInAnyOrder(firstCreated.verificationId(), secondCreated.verificationId());
            assertThat(response.content())
                    .extracting(VerificationListResponse.Item::createdAt)
                    .isSortedAccordingTo(Comparator.reverseOrder());
        }

        @Test
        void status로_필터링하면_해당_상태의_요청만_반환된다() {
            User approved = saveUser();
            User pending = saveOtherUser();
            VerificationCreateResponse approvedCreated = verificationService.createVerification(
                    approved.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));
            verificationService.approveVerification(approvedCreated.verificationId());
            verificationService.createVerification(
                    pending.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));

            VerificationListResponse response =
                    verificationService.getVerifications(VerificationStatus.PENDING, PageRequest.of(0, 20));

            assertThat(response.content()).hasSize(1);
            VerificationListResponse.Item item = response.content().get(0);
            assertThat(item.status()).isEqualTo("PENDING");
            assertThat(item.user().studentId()).isEqualTo(OTHER_STUDENT_ID);
            assertThat(item.user().nickname()).isEqualTo(OTHER_NICKNAME);
            assertThat(item.user().roomNumber()).isEqualTo(OTHER_ROOM_NUMBER);
        }

        @Test
        void 페이지_크기에_맞춰_페이징된_결과가_반환된다() {
            User first = saveUser();
            User second = saveOtherUser();
            verificationService.createVerification(
                    first.getId(), new VerificationCreateRequest(VERIFICATION_IMAGE_URL));
            verificationService.createVerification(
                    second.getId(), new VerificationCreateRequest(OTHER_VERIFICATION_IMAGE_URL));

            VerificationListResponse response = verificationService.getVerifications(null, PageRequest.of(0, 1));

            assertThat(response.totalElements()).isEqualTo(2L);
            assertThat(response.totalPages()).isEqualTo(2);
            assertThat(response.pageNumber()).isEqualTo(0);
            assertThat(response.content()).hasSize(1);
        }

        @Test
        void 요청이_없으면_빈_목록이_반환된다() {
            VerificationListResponse response = verificationService.getVerifications(null, PageRequest.of(0, 20));

            assertThat(response.content()).isEmpty();
            assertThat(response.totalElements()).isZero();
        }
    }

    private User saveUser() {
        User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
        return userRepository.save(user);
    }

    private User saveOtherUser() {
        User user = User.signup(
                DORMITORY, OTHER_ROOM_NUMBER, OTHER_STUDENT_ID, OTHER_NAME, OTHER_NICKNAME, ENCODED_PASSWORD);
        return userRepository.save(user);
    }
}
