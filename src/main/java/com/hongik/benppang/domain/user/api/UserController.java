package com.hongik.benppang.domain.user.api;

import com.hongik.benppang.domain.user.dto.request.UserUpdateRequest;
import com.hongik.benppang.domain.user.dto.request.UserVerificationRequest;
import com.hongik.benppang.domain.user.dto.response.UserMeResponse;
import com.hongik.benppang.domain.user.dto.response.UserParticipationResponse;
import com.hongik.benppang.domain.user.dto.response.UserPostResponse;
import com.hongik.benppang.domain.user.dto.response.UserVerificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User", description = "회원/마이페이지 API")
@RestController
@RequestMapping("/users")
public class UserController {

    @Operation(summary = "내 정보 조회")
    @GetMapping("/me")
    public ResponseEntity<UserMeResponse> getMe() {
        return ResponseEntity.ok(
                UserMeResponse.of(1L, "C123456", "홍길동", "길동쓰", "제2기숙사", "101호", "ROLE_USER", "APPROVED"));
    }

    @Operation(summary = "내 정보 수정")
    @PutMapping("/me")
    public ResponseEntity<Void> updateMe(@Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "기숙사 인증 요청")
    @PostMapping("/me/verifications")
    public ResponseEntity<UserVerificationResponse> requestVerification(
            @Valid @RequestBody UserVerificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(UserVerificationResponse.of(1L));
    }

    @Operation(summary = "내가 작성한 구매 게시글 목록 조회")
    @GetMapping("/me/posts")
    public ResponseEntity<List<UserPostResponse>> getMyPosts() {
        return ResponseEntity.ok(List.of(UserPostResponse.of(
                1L, "햇반 24개입 공동구매", "IN_PROGRESS", 3, 4, LocalDateTime.parse("2026-05-13T12:00:00"))));
    }

    @Operation(summary = "내가 참여한 구매 게시글 목록 조회")
    @GetMapping("/me/participations")
    public ResponseEntity<List<UserParticipationResponse>> getMyParticipations() {
        return ResponseEntity.ok(List.of(UserParticipationResponse.of(
                2L, "물티슈 10팩 나눔합니다", "CLOSED", 2, 2, LocalDateTime.parse("2026-05-12T15:30:00"))));
    }
}
