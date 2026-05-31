package com.hongik.benppang.domain.verification.api;

import com.hongik.benppang.domain.verification.application.VerificationService;
import com.hongik.benppang.domain.verification.dto.request.VerificationCreateRequest;
import com.hongik.benppang.domain.verification.dto.response.VerificationCreateResponse;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Verification", description = "기숙사 인증 API (유저용)")
@RestController
@RequestMapping("/verifications")
@RequiredArgsConstructor
public class VerificationController {

    private final VerificationService verificationService;

    @Operation(summary = "기숙사 인증 요청")
    @PostMapping
    public ResponseEntity<VerificationCreateResponse> createVerification(
            @AuthenticationPrincipal PrincipalDetails principal,
            @Valid @RequestBody VerificationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(verificationService.createVerification(principal.getUserId(), request));
    }
}
