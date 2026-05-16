# EXCEPTION.md

이 문서는 본 프로젝트의 공용 예외 처리 전략에 대해 설명합니다.

---

## 예외 처리 전략

- 모든 비즈니스 로직 예외는 `CustomException`을 사용하여 처리합니다.
- 비즈니스 로직 처리 시 발생할 수 있는 모든 예외 상황별 상태 코드와 메시지를 `ErrorCode` Enum으로 저장합니다.
- 예외 발생 시 상황에 맞는 `ErrorCode`를 담아 `CustomException.from(ErrorCode errorCode)`으로 예외를 생성합니다.

### GlobalExceptionHandler

- `global/exception/GlobalExceptionHandler`는 HTTP 요청 처리 중 발생한 모든 예외를 중앙에서 처리합니다:
- `CustomException` 발생 시 내부 ErrorCode의 상태 코드와 메시지를 사용해 응답을 생성해 반환합니다.
- 예상 가능한 일반적인 예외 발생 시 `ResponseEntityExceptionHandler`에서 정의된 방식으로 응답을 반환합니다.
- 처리하지 못한 나머지 모든 예외는 error 로그를 남긴 후 500 상태 코드로 응답합니다.

---

## 참고 문서

상위 문서:
- [CLAUDE.md](CLAUDE.md) - 프로젝트 전체 개요로 돌아가기

관련 문서:
- [DOMAIN.md](DOMAIN.md) - 도메인 로직 아키텍처