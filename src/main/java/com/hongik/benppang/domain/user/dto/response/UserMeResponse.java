package com.hongik.benppang.domain.user.dto.response;

import com.hongik.benppang.domain.user.domain.User;
import io.swagger.v3.oas.annotations.media.Schema;

public record UserMeResponse(
        @Schema(description = "사용자 ID", example = "1") Long userId,
        @Schema(description = "학번", example = "C123456") String studentId,
        @Schema(description = "실명", example = "홍길동") String name,
        @Schema(description = "닉네임", example = "길동쓰") String nickname,
        @Schema(description = "거주 기숙사", example = "제2기숙사") String dormitory,
        @Schema(description = "거주 호수", example = "101호") String roomNumber,
        @Schema(description = "권한", example = "ROLE_USER") String role,
        @Schema(description = "기숙사 인증 상태", example = "APPROVED") String verificationStatus) {

    public static UserMeResponse from(User user) {
        return new UserMeResponse(
                user.getId(),
                user.getStudentId(),
                user.getName(),
                user.getNickname(),
                user.getDormitory(),
                user.getRoomNumber(),
                user.getRole().name(),
                user.getVerificationStatus().name());
    }
}
