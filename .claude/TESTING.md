# TESTING.md

이 문서는 본 프로젝트의 테스트 구조, 작성 가이드, 테스트 명령어를 설명합니다.

---

## 테스트 라이브러리

- 테스트 프레임워크: JUnit 5 (Jupiter)
- 어설션 라이브러리: AssertJ
- 스프링 통합 테스트: Spring Boot Test

---

## 테스트 구조

### 테스트 계층

디렉토리 구조: `src/test/java/`
- `acceptance/` - 시나리오 기반 인수 테스트
- `config/` - 테스트 전용 설정 클래스 (`TestQuerydslConfig.java`, `TestSyncExecutorConfig.java`, `TestHelperConfig.java`)
- `constant/` - 도메인별 테스트 상수 (`TestUserConstant.java`, `TestPostConstant.java` 등)
- `domain/[domain]/application/` - [Domain]ServiceTest.java (애플리케이션 서비스 통합 테스트)
- `domain/[domain]/domain/` - [Domain].java, [Domain]Service.java (도메인 로직 단위 테스트)
- `global/` - 전역 컴포넌트 테스트 (어노테이션, Runner, Util 클래스 등)
- `helper/` - 테스트 헬퍼 클래스 (`BaseIntegrationTest.java`, `FixtureHelper.java`, `InMemoryLockUtil` 등)

### 테스트 환경 설정

프로필: `test`

데이터베이스:
- 프로덕션: MySQL 8.4+
- 테스트: H2 인메모리 DB (자동 활성화)

## 테스트 작성 가이드

### 테스트 이름 지정 관례

테스트 클래스 이름
- `{클래스}Test`
- 예: `UserServiceTest`, `UserValidatorTest`

테스트 메서드 이름:
- 상황과 결과를 설명하는 이름을 한글로 작성
- 같은 상황에서 여러 케이스의 테스트가 필요한 경우 `@Nested`와 inner class를 활용해 작성
- inner 클래스의 이름은 `...할 때`로 작성, 메서드 이름은 `...한다`로 상황과 결과가 이어지게 작성

### 테스트 종류

프로젝트의 테스트는 두 가지 종류로 나뉩니다:
- 단위 테스트: 엔티티 도메인 로직, 도메인 서비스 로직 검증 (Spring 의존성 X)
- 통합 테스트: 애플리케이션 서비스 로직 검증 (SpringBootTest 이용, IntegrationTest 상속으로 애플리케이션 컨텍스트 재활용)

### Repository 단위 테스트 금지

`*Repository`, `*RepositoryImpl` (QueryDSL 커스텀 구현 포함)에 대한 별도 단위/통합 테스트는 작성하지 않습니다. Repository는 Service/UseCase의 하위 협력자로만 검증합니다.

이유:
- Repository는 Service/UseCase의 통합 테스트 흐름에서 자연스럽게 호출되어 함께 검증됨
- 별도 Repository 테스트는 SQL/QueryDSL 표현을 그대로 재현해 결합도만 높이고, 비즈니스 의미를 검증하지 않음
- 동일 시나리오를 Service/UseCase 레벨에서 검증하면 비즈니스 행동(왜 이 쿼리가 이렇게 동작해야 하는지)까지 함께 박제됨

대체 방법 — Repository 동작에 대한 검증이 필요하면 해당 메서드를 호출하는 Service/UseCase의 통합 테스트(`[Domain]ServiceTest`, `[Domain]UseCaseTest`)에 케이스를 추가합니다.

### 검증 관례

- AssertJ를 사용하여 검증합니다.
- 검증 메서드는 항상 와일드카드 static import를 사용합니다.
- 비교 및 검증에 사용되는 주요 상수는 given 단계에서 미리 변수로 지정해둡니다.

---

## 단위 테스트 (Unit Tests)

Spring 의존성 없이 엔티티와 도메인 서비스의 비즈니스 로직을 검증합니다.

테스트 위치: `src/test/java/kr/co/fisolution/copyright/domain/[domain]/domain/`

기본 원칙:
- Spring 컨텍스트를 로드하지 않음
- 순수 Java 객체로 테스트 작성
- 빠른 실행 속도로 즉각적인 피드백 가능
- 비즈니스 규칙 검증에 집중

테스트 작성 방법:
- JUnit 5 `@Test` 어노테이션 사용
- given-when-then 패턴으로 테스트 구조화
- 메서드 호출 후 상태 변화 검증

검증 방식 (AssertJ):
- 엔티티 상태 변화 확인
- 도메인 서비스의 계산 결과 검증
- 비즈니스 규칙 위반 시 예외 발생 확인

예외 처리 테스트:
- 예외 발생 여부 확인: assertThatThrownBy()
- CustomException 발생 확인
- 올바른 ErrorCode 할당 확인
- 비즈니스 규칙 위반 케이스 테스트

데이터 준비:
- 테스트 내에서 필요한 객체를 직접 생성 혹은 `FixtureHelper` 사용
- 하드코딩 대신 `constant/` 패키지의 도메인별 상수 클래스 사용 (`TestUserConstant` 등)
- 상수는 `import static ... .Test{Domain}Constant.*` 형태로 와일드카드 static import해서 사용
- 최소한의 필수 데이터만 포함
- 명확한 변수명으로 의도 드러내기

### 테스트 헬퍼

#### 테스트 상수 (`constant/Test{Domain}Constant.java`)

단위 테스트에서 반복되는 테스트용 값을 **도메인별로 분리된 상수 클래스**에 보관합니다.

- 위치: `src/test/java/com/hongik/benppang/constant/`
- 네이밍: `Test` + 도메인명 + `Constant` (예: `TestUserConstant`, `TestPostConstant`)
- 구조: `private` 생성자를 가진 `final` 클래스에 `public static final` 상수만 정의
- 사용: `import static com.hongik.benppang.constant.TestUserConstant.*;` 형태로 와일드카드 static import
- 예시 상수:
    - User 도메인: `DORMITORY`, `ROOM_NUMBER`, `STUDENT_ID`, `NAME`, `NICKNAME`, `ENCODED_PASSWORD`

#### FixtureHelper (`helper/FixtureHelper.java`)

도메인 엔티티의 테스트 픽스처를 생성하는 유틸리티 클래스입니다.

사용 원칙:
- 여러 도메인 테스트에서 공통으로 사용하는 엔티티 생성만 추출
- 단일 도메인에서만 사용되는 의존성 없는 생성 코드(예: Coupon, SmsCode)는 추출 대상에서 제외
- static import 없이 `FixtureHelper.createFreeUser(1L)` 형태로 직접 사용

---

## 통합 테스트 (Integration Tests)

Spring 컨텍스트를 로드하여 애플리케이션 서비스의 통합 로직을 검증합니다.

테스트 위치: `src/test/java/kr/co/fisolution/copyright/domain/[domain]/application/`

기본 설정:
- `@IntegrationTest`를 상속받아 공통 설정 사용, 애플리케이션 컨텍스트 재활용
- `@Autowired`로 필요한 서비스, 저장소 주입
- `@Test`로 테스트 메서드 정의

테스트 작성 방법:
- given-when-then 패턴으로 테스트 작성
- 단순 조회 로직은 테스트 필수 X (복잡한 조회 결과 혹은 데이터 상태 변경 로직 위주 테스트)
- 도메인 로직 단위 테스트에서 검증하는 내용은 중복 검증 X
- 애플리케이션 서비스 간 흐름과 외부 시스템 통합 검증

데이터 준비 (given 단계):

방법 1: 서비스 이용 저장 (권장)
- 요청 DTO 생성 후 애플리케이션 서비스의 생성 메서드로 저장
- 비즈니스 로직을 따라 데이터 준비
- 요청 DTO 생성이 반복되는 경우 테스트 클래스의 private build 메서드로 추출
  - 해당 nested class 내부에서만 사용되는 경우 그 블럭에서 정의
  - 클래스 전체에서 사용되는 경우 최하단에서 정의

방법 2: BaseIntegrationTest 헬퍼 메서드 이용
- BaseIntegrationTest에 이미 존재하는 데이터 생성 메서드 활용 (`createDefaultProject()`)
- 여러 도메인에 걸쳐 공통적으로 사용되는 기본 데이터 세팅등에 활용

방법 3: 직접 저장 (비권장)
- repository.save()로 엔티티 직접 저장
- 간단한 테스트에만 사용, 비즈니스 로직을 우회하므로 제한적 사용

검증 (when & then 단계):
- AssertJ를 사용하여 반환된 결과 객체의 필드 값 검증
- 데이터베이스 상태 변화 확인 (repository.findById() 등으로 재조회)
- 예상과 일치하는 예외 발생 여부 검증

예외 처리 테스트:
- AssertJ의 assertThatThrownBy() 사용
- CustomException 발생 확인
- 올바른 ErrorCode 할당 확인
- 비즈니스 규칙 위반 케이스 테스트

데이터베이스 자동 정리:
- BaseIntegrationTest의 `@BeforeEach` 메서드에서 DB 정리 로직이 자동 활성화
- 각 테스트 시작 전 자동으로 데이터 정리, AUTO_INCREMENT 값을 1로 재설정
- 테스트 간 데이터 격리 보장
- 테스트 데이터가 실제 DB에 저장되지 않음

---

## 테스트 실행 명령어

### 전체 테스트 실행

```bash
# 모든 테스트 실행
./gradlew test

# 특정 테스트 클래스 실행
./gradlew test --tests BookServiceTest

# 특정 테스트 메서드 실행
./gradlew test --tests BookServiceTest.testCreateBook

# 모든 검증 (테스트 + 포맷팅 체크)
./gradlew check
```

### 빌드 및 테스트 문제 해결

```bash
# Gradle 캐시 정리 후 재빌드
./gradlew clean build

# 상세 로그 출력
./gradlew test --debug
```

## 테스트 Best Practices

1. 단일 책임: 각 테스트는 하나의 행동만 테스트
2. 명확한 이름: 테스트 목적이 명확하게 드러나야 함
3. 격리: 테스트 간 독립성 유지
4. 반복성: 같은 테스트를 여러 번 실행해도 결과 동일

---

## 참고 문서

상위 문서:
- [CLAUDE.md](CLAUDE.md) - 프로젝트 전체 개요로 돌아가기

관련 문서:
- [DOMAIN.md](DOMAIN.md) - 도메인 로직 아키텍처