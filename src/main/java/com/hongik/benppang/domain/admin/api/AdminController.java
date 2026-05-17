package com.hongik.benppang.domain.admin.api;

import com.hongik.benppang.domain.admin.dto.request.AdminVerificationRejectRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin", description = "관리자 API (기숙사 인증 승인/거절)")
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Operation(summary = "기숙사 인증 요청 승인 처리")
    @PostMapping("/verifications/{verificationId}/approve")
    public ResponseEntity<Void> approveVerification(@PathVariable Long verificationId) {
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "기숙사 인증 요청 거절 처리")
    @PostMapping("/verifications/{verificationId}/reject")
    public ResponseEntity<Void> rejectVerification(
            @PathVariable Long verificationId, @Valid @RequestBody AdminVerificationRejectRequest request) {
        return ResponseEntity.ok().build();
    }
}
