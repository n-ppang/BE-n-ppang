package com.hongik.benppang.domain.verification.dto.response;

import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.domain.verification.domain.Verification;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

public record VerificationListResponse(
        @Schema(description = "인증 요청 목록") List<Item> content,
        @Schema(description = "현재 페이지 번호", example = "0") Integer pageNumber,
        @Schema(description = "전체 페이지 수", example = "5") Integer totalPages,
        @Schema(description = "전체 요청 수", example = "100") Long totalElements) {

    public static VerificationListResponse of(
            List<Verification> content, Integer pageNumber, Integer totalPages, Long totalElements) {
        List<Item> items = content.stream().map(Item::from).toList();
        return new VerificationListResponse(items, pageNumber, totalPages, totalElements);
    }

    public record Item(
            @Schema(description = "기숙사 인증 요청 ID", example = "1") Long verificationId,
            @Schema(description = "증빙 이미지 URL", example = "https://s3.bucket.url/images/verify.png") String imageUrl,
            @Schema(description = "인증 상태", example = "PENDING") String status,
            @Schema(description = "거절 사유 (거절 시에만 존재)", nullable = true) String rejectReason,
            @Schema(description = "요청 생성 일시", example = "2026-05-13T12:00:00") LocalDateTime createdAt,
            @Schema(description = "신청자 정보") UserInfo user) {

        public static Item from(Verification verification) {
            return new Item(
                    verification.getId(),
                    verification.getImageUrl(),
                    verification.getStatus().name(),
                    verification.getRejectReason(),
                    verification.getCreatedAt(),
                    UserInfo.from(verification.getUser()));
        }
    }

    public record UserInfo(
            @Schema(description = "사용자 ID", example = "1") Long userId,
            @Schema(description = "학번", example = "C123456") String studentId,
            @Schema(description = "실명", example = "홍길동") String name,
            @Schema(description = "닉네임", example = "길동쓰") String nickname,
            @Schema(description = "거주 기숙사", example = "제2기숙사") String dormitory,
            @Schema(description = "거주 호수", example = "101호") String roomNumber) {

        public static UserInfo from(User user) {
            return new UserInfo(
                    user.getId(),
                    user.getStudentId(),
                    user.getName(),
                    user.getNickname(),
                    user.getDormitory(),
                    user.getRoomNumber());
        }
    }
}
