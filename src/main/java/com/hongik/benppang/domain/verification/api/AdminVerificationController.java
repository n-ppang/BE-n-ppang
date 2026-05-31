package com.hongik.benppang.domain.verification.api;

import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.domain.verification.application.VerificationService;
import com.hongik.benppang.domain.verification.dto.request.VerificationRejectRequest;
import com.hongik.benppang.domain.verification.dto.response.VerificationListResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin Verification", description = "기숙사 인증 API (어드민용)")
@RestController
@RequestMapping("/admin/verifications")
@RequiredArgsConstructor
public class AdminVerificationController {

    private final VerificationService verificationService;

    @Operation(summary = "기숙사 인증 요청 목록 조회", description = "status 미지정 시 전체 조회. 항상 최신순으로 정렬되며 정렬 파라미터는 무시됩니다.")
    @GetMapping
    public ResponseEntity<VerificationListResponse> getVerifications(
            @RequestParam(required = false) VerificationStatus status, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(verificationService.getVerifications(status, pageable));
    }

    @Operation(summary = "기숙사 인증 요청 승인 처리")
    @PostMapping("/{verificationId}/approve")
    public ResponseEntity<Void> approveVerification(@PathVariable Long verificationId) {
        verificationService.approveVerification(verificationId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "기숙사 인증 요청 거절 처리")
    @PostMapping("/{verificationId}/reject")
    public ResponseEntity<Void> rejectVerification(
            @PathVariable Long verificationId, @Valid @RequestBody VerificationRejectRequest request) {
        verificationService.rejectVerification(verificationId, request);
        return ResponseEntity.ok().build();
    }
}
