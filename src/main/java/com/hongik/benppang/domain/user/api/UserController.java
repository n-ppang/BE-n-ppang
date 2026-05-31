package com.hongik.benppang.domain.user.api;

import com.hongik.benppang.domain.user.application.UserService;
import com.hongik.benppang.domain.user.dto.request.UserUpdateRequest;
import com.hongik.benppang.domain.user.dto.response.UserMeResponse;
import com.hongik.benppang.domain.user.dto.response.UserPostSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User", description = "회원/마이페이지 API")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "내 정보 조회")
    @GetMapping("/me")
    public ResponseEntity<UserMeResponse> getMe() {
        return ResponseEntity.ok(userService.getMe());
    }

    @Operation(summary = "내 정보 수정")
    @PutMapping("/me")
    public ResponseEntity<Void> updateMe(@Valid @RequestBody UserUpdateRequest request) {
        userService.updateMe(request);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "내가 작성한 구매 게시글 목록 조회")
    @GetMapping("/me/posts")
    public ResponseEntity<List<UserPostSummaryResponse>> getMyPosts() {
        return ResponseEntity.ok(userService.getMyPosts());
    }

    @Operation(summary = "내가 참여한 구매 게시글 목록 조회")
    @GetMapping("/me/participations")
    public ResponseEntity<List<UserPostSummaryResponse>> getMyParticipations() {
        return ResponseEntity.ok(userService.getMyParticipations());
    }
}
