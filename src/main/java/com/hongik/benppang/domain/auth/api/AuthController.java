package com.hongik.benppang.domain.auth.api;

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
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = "인증 API (회원가입/중복검증/로그인)")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Operation(summary = "회원가입")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/signup")
    public AuthSignupResponse signup(@Valid @RequestBody AuthSignupRequest request) {
        return AuthSignupResponse.of(1L);
    }

    @Operation(summary = "학번 중복 검증")
    @PostMapping("/check-student-id")
    public AuthCheckStudentIdResponse checkStudentId(@Valid @RequestBody AuthCheckStudentIdRequest request) {
        return AuthCheckStudentIdResponse.of(true);
    }

    @Operation(summary = "닉네임 중복 검증")
    @PostMapping("/check-nickname")
    public AuthCheckNicknameResponse checkNickname(@Valid @RequestBody AuthCheckNicknameRequest request) {
        return AuthCheckNicknameResponse.of(true);
    }

    @Operation(summary = "로그인")
    @PostMapping("/login")
    public AuthLoginResponse login(@Valid @RequestBody AuthLoginRequest request) {
        return AuthLoginResponse.of("eyJhbGciOiJIUzI1NiIsInR5c...");
    }
}
