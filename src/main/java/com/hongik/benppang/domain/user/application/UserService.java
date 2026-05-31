package com.hongik.benppang.domain.user.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.participation.dao.ParticipationRepository;
import com.hongik.benppang.domain.post.dao.PostRepository;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.domain.user.dto.request.UserUpdateRequest;
import com.hongik.benppang.domain.user.dto.response.UserMeResponse;
import com.hongik.benppang.domain.user.dto.response.UserPostSummaryResponse;
import com.hongik.benppang.global.auth.util.UserUtil;
import com.hongik.benppang.global.exception.CustomException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserUtil userUtil;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final ParticipationRepository participationRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserMeResponse getMe() {
        User user = userUtil.getCurrentUser();
        return UserMeResponse.of(
                user.getId(),
                user.getStudentId(),
                user.getName(),
                user.getNickname(),
                user.getDormitory(),
                user.getRoomNumber(),
                user.getRole().name(),
                user.getVerificationStatus().name());
    }

    @Transactional
    public void updateMe(UserUpdateRequest request) {
        User user = userUtil.getCurrentUser();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw CustomException.from(AUTH_INVALID_PASSWORD);
        }

        String newNickname = resolveNickname(user, request.nickname());
        String newEncodedPassword = resolvePassword(user, request.newPassword());
        user.update(newNickname, newEncodedPassword);
        userRepository.save(user);
        log.info("회원 정보 수정: userId={}", user.getId());
    }

    @Transactional(readOnly = true)
    public List<UserPostSummaryResponse> getMyPosts() {
        User user = userUtil.getCurrentUser();
        return postRepository.findAllByAuthor_IdOrderByCreatedAtDesc(user.getId()).stream()
                .map(UserPostSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserPostSummaryResponse> getMyParticipations() {
        User user = userUtil.getCurrentUser();
        return participationRepository.findParticipatedPostsByUserId(user.getId()).stream()
                .map(UserPostSummaryResponse::from)
                .toList();
    }

    private String resolveNickname(User user, String requestedNickname) {
        if (requestedNickname == null || requestedNickname.isBlank()) {
            return user.getNickname();
        }
        if (requestedNickname.equals(user.getNickname())) {
            return user.getNickname();
        }
        if (userRepository.existsByNickname(requestedNickname)) {
            throw CustomException.from(USER_NICKNAME_DUPLICATED);
        }
        return requestedNickname;
    }

    private String resolvePassword(User user, String newPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            return user.getPassword();
        }
        return passwordEncoder.encode(newPassword);
    }
}
