package com.hongik.benppang.domain.verification.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.domain.verification.dao.VerificationRepository;
import com.hongik.benppang.domain.verification.domain.Verification;
import com.hongik.benppang.domain.verification.dto.request.VerificationCreateRequest;
import com.hongik.benppang.domain.verification.dto.request.VerificationRejectRequest;
import com.hongik.benppang.domain.verification.dto.response.VerificationCreateResponse;
import com.hongik.benppang.global.auth.util.UserUtil;
import com.hongik.benppang.global.exception.CustomException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final VerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final UserUtil userUtil;

    @Transactional
    public VerificationCreateResponse createVerification(VerificationCreateRequest request) {
        User currentUser = userUtil.getCurrentUser();

        if (currentUser.isVerificationApproved()) {
            throw CustomException.from(VERIFICATION_ALREADY_APPROVED);
        }
        if (verificationRepository.existsByUser_IdAndStatus(currentUser.getId(), VerificationStatus.PENDING)) {
            throw CustomException.from(VERIFICATION_ALREADY_REQUESTED);
        }

        currentUser.markVerificationPending();
        userRepository.save(currentUser);

        Verification verification = Verification.create(currentUser, request.imageUrl());
        verificationRepository.save(verification);

        log.info("기숙사 인증 요청: verificationId={}, userId={}", verification.getId(), currentUser.getId());
        return VerificationCreateResponse.of(verification.getId());
    }

    @Transactional
    public void approveVerification(Long verificationId) {
        Verification verification = verificationRepository
                .findByIdFetch(verificationId)
                .orElseThrow(() -> CustomException.from(VERIFICATION_NOT_FOUND));

        verification.approve();
        verification.getUser().approveVerification();

        verificationRepository.save(verification);
        userRepository.save(verification.getUser());

        log.info(
                "기숙사 인증 승인: verificationId={}, userId={}",
                verificationId,
                verification.getUser().getId());
    }

    @Transactional
    public void rejectVerification(Long verificationId, VerificationRejectRequest request) {
        Verification verification = verificationRepository
                .findByIdFetch(verificationId)
                .orElseThrow(() -> CustomException.from(VERIFICATION_NOT_FOUND));

        verification.reject(request.rejectReason());
        verification.getUser().rejectVerification();

        verificationRepository.save(verification);
        userRepository.save(verification.getUser());

        log.info(
                "기숙사 인증 거절: verificationId={}, userId={}",
                verificationId,
                verification.getUser().getId());
    }
}
