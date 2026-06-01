package com.hongik.benppang.global.exception;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    SERVER_ERROR(INTERNAL_SERVER_ERROR, "서버 에러가 발생했습니다. 관리자에게 문의 바랍니다."),
    INVALID_INPUT_VALUE(BAD_REQUEST, "입력값이 올바르지 않습니다."),
    LOCK_ACQUIRE_FAILED(CONFLICT, "요청이 많아 처리에 실패했습니다. 잠시 후 다시 시도해 주세요."),

    DATA_INTEGRITY_VIOLATION(CONFLICT, "데이터 제약 조건을 위반했습니다."),

    USER_NOT_FOUND(NOT_FOUND, "사용자를 찾을 수 없습니다."),
    USER_STUDENT_ID_DUPLICATED(CONFLICT, "이미 사용 중인 학번입니다."),
    USER_NICKNAME_DUPLICATED(CONFLICT, "이미 사용 중인 닉네임입니다."),

    AUTH_INVALID_PASSWORD(UNAUTHORIZED, "비밀번호가 일치하지 않습니다."),
    AUTH_UNAUTHENTICATED(UNAUTHORIZED, "인증이 필요합니다."),
    AUTH_INVALID_TOKEN(UNAUTHORIZED, "유효하지 않은 인증 토큰입니다."),
    AUTH_FORBIDDEN(FORBIDDEN, "접근 권한이 없습니다."),

    POST_NOT_FOUND(NOT_FOUND, "게시글을 찾을 수 없습니다."),
    POST_FORBIDDEN(FORBIDDEN, "게시글에 대한 권한이 없습니다."),
    POST_ALREADY_CLOSED(CONFLICT, "이미 마감된 게시글입니다."),
    POST_HAS_PARTICIPANTS(CONFLICT, "참여자가 존재하여 삭제할 수 없습니다."),
    POST_MAX_PARTICIPANTS_INVALID(CONFLICT, "마감 인원은 현재 참여 인원보다 작을 수 없습니다."),
    POST_MAX_PARTICIPANTS_REACHED(CONFLICT, "이미 모집 인원이 마감되었습니다."),
    POST_HAS_NO_PARTICIPANTS_TO_DECREASE(CONFLICT, "감소시킬 참여 인원이 없습니다."),

    PARTICIPATION_ALREADY_EXISTS(CONFLICT, "이미 참여 중인 공동구매입니다."),
    PARTICIPATION_NOT_FOUND(NOT_FOUND, "참여 내역을 찾을 수 없습니다."),

    COMMENT_NOT_FOUND(NOT_FOUND, "댓글을 찾을 수 없습니다."),
    COMMENT_FORBIDDEN(FORBIDDEN, "댓글에 대한 권한이 없습니다."),

    LIKE_ALREADY_EXISTS(CONFLICT, "이미 좋아요한 게시글입니다."),
    LIKE_NOT_FOUND(NOT_FOUND, "좋아요 내역을 찾을 수 없습니다."),

    SHARE_NOT_FOUND(NOT_FOUND, "나눔 게시글을 찾을 수 없습니다."),
    SHARE_FORBIDDEN(FORBIDDEN, "나눔 게시글에 대한 권한이 없습니다."),

    VERIFICATION_NOT_FOUND(NOT_FOUND, "기숙사 인증 요청을 찾을 수 없습니다."),
    VERIFICATION_ALREADY_REQUESTED(CONFLICT, "이미 처리 대기 중인 기숙사 인증 요청이 있습니다."),
    VERIFICATION_ALREADY_APPROVED(CONFLICT, "이미 기숙사 인증이 완료된 사용자입니다."),
    VERIFICATION_ALREADY_PROCESSED(CONFLICT, "이미 처리된 기숙사 인증 요청입니다."),

    IMAGE_INVALID_FILE(BAD_REQUEST, "업로드할 이미지 파일이 비어 있습니다."),
    IMAGE_INVALID_FORMAT(BAD_REQUEST, "지원하지 않는 이미지 형식입니다. (jpg, png만 허용)"),
    IMAGE_SIZE_EXCEEDED(BAD_REQUEST, "이미지 크기가 허용 한도를 초과했습니다."),
    IMAGE_UPLOAD_FAILED(INTERNAL_SERVER_ERROR, "이미지 업로드에 실패했습니다.");

    private final HttpStatus status;
    private final String message;
}
