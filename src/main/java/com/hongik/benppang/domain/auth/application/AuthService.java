package com.hongik.benppang.domain.auth.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.auth.dto.request.AuthCheckNicknameRequest;
import com.hongik.benppang.domain.auth.dto.request.AuthCheckStudentIdRequest;
import com.hongik.benppang.domain.auth.dto.request.AuthLoginRequest;
import com.hongik.benppang.domain.auth.dto.request.AuthSignupRequest;
import com.hongik.benppang.domain.auth.dto.response.AuthCheckNicknameResponse;
import com.hongik.benppang.domain.auth.dto.response.AuthCheckStudentIdResponse;
import com.hongik.benppang.domain.auth.dto.response.AuthLoginResponse;
import com.hongik.benppang.domain.auth.dto.response.AuthSignupResponse;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.security.JwtService;
import com.hongik.benppang.global.exception.CustomException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthSignupResponse signup(AuthSignupRequest request) {
        if (userRepository.existsByStudentId(request.studentId())) {
            throw CustomException.from(USER_STUDENT_ID_DUPLICATED);
        }
        if (userRepository.existsByNickname(request.nickname())) {
            throw CustomException.from(USER_NICKNAME_DUPLICATED);
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        User user = User.signup(
                request.dormitory(),
                request.roomNumber(),
                request.studentId(),
                request.name(),
                request.nickname(),
                encodedPassword);
        userRepository.save(user);
        log.info("회원가입 성공: userId={}", user.getId());

        String accessToken = jwtService.createAccessToken(user.getId(), user.getRole(), user.getVerificationStatus());
        return AuthSignupResponse.of(user.getId(), accessToken);
    }

    @Transactional(readOnly = true)
    public AuthCheckStudentIdResponse checkStudentId(AuthCheckStudentIdRequest request) {
        boolean isAvailable = !userRepository.existsByStudentId(request.studentId());
        return AuthCheckStudentIdResponse.of(isAvailable);
    }

    @Transactional(readOnly = true)
    public AuthCheckNicknameResponse checkNickname(AuthCheckNicknameRequest request) {
        boolean isAvailable = !userRepository.existsByNickname(request.nickname());
        return AuthCheckNicknameResponse.of(isAvailable);
    }

    @Transactional(readOnly = true)
    public AuthLoginResponse login(AuthLoginRequest request) {
        User user = userRepository
                .findByStudentId(request.studentId())
                .orElseThrow(() -> CustomException.from(USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw CustomException.from(AUTH_INVALID_PASSWORD);
        }

        String accessToken = jwtService.createAccessToken(user.getId(), user.getRole(), user.getVerificationStatus());
        return AuthLoginResponse.of(accessToken);
    }
}
