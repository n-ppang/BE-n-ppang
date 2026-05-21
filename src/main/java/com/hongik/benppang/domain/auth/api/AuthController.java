package com.hongik.benppang.domain.auth.api;

import com.hongik.benppang.domain.auth.application.AuthService;
import com.hongik.benppang.domain.auth.dto.request.AuthCheckNicknameRequest;
import com.hongik.benppang.domain.auth.dto.request.AuthCheckStudentIdRequest;
import com.hongik.benppang.domain.auth.dto.request.AuthLoginRequest;
import com.hongik.benppang.domain.auth.dto.request.AuthSignupRequest;
import com.hongik.benppang.domain.auth.dto.response.AuthCheckNicknameResponse;
import com.hongik.benppang.domain.auth.dto.response.AuthCheckStudentIdResponse;
import com.hongik.benppang.domain.auth.dto.response.AuthLoginResponse;
import com.hongik.benppang.domain.auth.dto.response.AuthSignupResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = "인증 API (회원가입/중복검증/로그인)")
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "회원가입")
    @PostMapping("/signup")
    public ResponseEntity<AuthSignupResponse> signup(@Valid @RequestBody AuthSignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    @Operation(summary = "학번 중복 검증")
    @PostMapping("/check-student-id")
    public ResponseEntity<AuthCheckStudentIdResponse> checkStudentId(
            @Valid @RequestBody AuthCheckStudentIdRequest request) {
        return ResponseEntity.ok(authService.checkStudentId(request));
    }

    @Operation(summary = "닉네임 중복 검증")
    @PostMapping("/check-nickname")
    public ResponseEntity<AuthCheckNicknameResponse> checkNickname(
            @Valid @RequestBody AuthCheckNicknameRequest request) {
        return ResponseEntity.ok(authService.checkNickname(request));
    }

    @Operation(summary = "로그인")
    @PostMapping("/login")
    public ResponseEntity<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
