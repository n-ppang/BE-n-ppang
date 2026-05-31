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
import com.hongik.benppang.domain.verification.dto.response.VerificationListResponse;
import com.hongik.benppang.global.exception.CustomException;
import com.hongik.benppang.global.lock.DistributedLock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final VerificationRepository verificationRepository;
    private final UserRepository userRepository;

    @DistributedLock(key = "'verification:create:' + #userId")
    @Transactional
    public VerificationCreateResponse createVerification(Long userId, VerificationCreateRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> CustomException.from(USER_NOT_FOUND));

        if (user.isVerificationApproved()) {
            throw CustomException.from(VERIFICATION_ALREADY_APPROVED);
        }
        if (verificationRepository.existsByUser_IdAndStatus(userId, VerificationStatus.PENDING)) {
            throw CustomException.from(VERIFICATION_ALREADY_REQUESTED);
        }

        user.markVerificationPending();
        userRepository.save(user);

        Verification verification = Verification.create(user, request.imageUrl());
        verificationRepository.save(verification);

        log.info("기숙사 인증 요청: verificationId={}, userId={}", verification.getId(), userId);
        return VerificationCreateResponse.of(verification.getId());
    }

    @Transactional(readOnly = true)
    public VerificationListResponse getVerifications(VerificationStatus status, Pageable pageable) {
        Pageable pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        Page<Verification> page = (status == null)
                ? verificationRepository.findAllFetch(pageRequest)
                : verificationRepository.findAllByStatusFetch(status, pageRequest);
        return VerificationListResponse.of(
                page.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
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
