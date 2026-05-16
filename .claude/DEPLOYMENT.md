# DEPLOYMENT.md

이 문서는 프로젝트의 CI/CD 파이프라인, 배포 절차, AWS 인프라 관리를 설명합니다.
핵심: 빌드 및 배포는 GitHub Actions가 자동 처리합니다. 직접 배포 작업을 실행할 필요가 없습니다.

## 배포 개요

### 배포 전략

배포 과정:
1. 코드 커밋/푸시
2. GitHub Actions 트리거
3. 자동 빌드 및 테스트
4. Docker 이미지 생성
5. Docker Hub에 푸시
6. EC2에 배포

## PR 검증 워크플로우

워크플로우: .github/workflows/pull_request_check.yml

자동 실행: PR 생성 또는 커밋 푸시 시

검증 항목:
- Gradle 빌드
- 모든 테스트 실행
- 코드 포맷팅 검증 (spotlessCheck)
- 정적 분석 (선택사항)

PR 병합 요구사항:
- PR 검증 통과
- 코드 리뷰 1회 이상
- 충돌 해결

## Docker 배포 구성

### Dockerfile

위치: /Dockerfile

베이스 이미지: Amazon Corretto 25 (Java 25 LTS)

### 환경 변수 설정

환경변수 관리 방식:

Local 환경:
- 프로젝트 루트 폴더에 .env 파일 생성
- .gitignore에 .env 파일 등록하여 GitHub에 업로드되지 않도록 관리
- .env 파일은 절대로 외부에 노출되어선 안 됨
- 로컬 개발 시에만 사용

Prod 환경:
- 프로젝트 루트 폴더에 .env 파일 존재
- docker-compose를 사용해 컨테이너 시작시 환경변수로 주입

---

## 참고 문서

상위 문서:
- [CLAUDE.md](CLAUDE.md) - 프로젝트 전체 개요로 돌아가기