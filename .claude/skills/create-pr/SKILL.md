---
name: create-pr
description: >-
  현재 작업 브랜치를 origin에 push한 뒤 main을 대상으로 하는 Pull Request를
  팀 PR 템플릿(.github/PULL_REQUEST_TEMPLATE.md)에 맞춰 생성합니다. 브랜치
  이름에서 이슈 번호를 추출하고, 없으면 변경 내용에 맞는 이슈를 먼저 만든 뒤
  연결합니다. 사용자가 "PR 만들어줘", "PR 올려줘", "풀리퀘 생성", "이거 PR로
  올려", "머지 요청 만들어줘", "create a PR", "open a pull request" 등 작업
  결과를 PR로 올리려는 의도를 보이거나, 구현·검증·리뷰를 끝내고 머지 단계로
  넘어가려는 맥락이면 반드시 이 스킬을 사용하세요. 사용자가 템플릿이나 이슈
  연결을 명시적으로 언급하지 않아도, 작업을 PR로 마무리하려는 맥락이면 이
  스킬로 컨벤션에 맞는 PR을 만드세요.
---

# create-pr

현재 작업 브랜치를 `origin`에 push하고, `main`을 base로 하는 Pull Request를
**팀 PR 템플릿 양식 그대로** 채워 생성한다. 이슈 번호는 브랜치 이름에서 뽑되,
없으면 변경 내용에 맞는 이슈를 먼저 만들어 연결한다. 이 스킬의 핵심 가치는
매번 흔들리지 않게 이슈 연결·템플릿 채움·base 브랜치가 일관된 PR을 만드는 것이다.

## 사전 조건

PR을 만들기 전에 다음을 확인한다. 하나라도 어긋나면 진행하지 말고 한 줄로
알린 뒤 어떻게 할지 사용자에게 확인한다.

- **현재 브랜치가 `main`이 아니어야 한다.** `main`이면 PR을 만들 수 없으므로
  `/create-branch`로 작업 브랜치를 먼저 분기하라고 안내한다.
- **`origin/main` 대비 커밋이 있어야 한다.** `git fetch origin main` 후
  `git rev-list --count origin/main..HEAD`가 0이면 올릴 내용이 없는 것이므로
  그 사실을 보고하고 끝낸다.
- **`gh` CLI가 설치·인증되어 있어야 한다.** `gh auth status`로 확인한다.
  미설치/미인증이면 아래 "gh 준비"를 따른다.

### gh 준비

`gh` 인증은 대화형이라 스킬이 대신 처리할 수 없다. 미설치/미인증이면
사용자에게 프롬프트에서 직접 실행하도록 안내한 뒤, 완료되면 이어서 진행한다.

> `gh`가 없거나 인증되지 않았습니다. 프롬프트에 아래를 입력해 주세요:
> `! brew install gh` (미설치 시) → `! gh auth login`
> 완료되면 알려주시면 PR 생성을 이어서 진행하겠습니다.

## 이슈 번호 규칙

브랜치 네이밍 컨벤션은 `{subject}/{issue-number}-{title}` 이다
(예: `feat/12-create-user-api` → 이슈 번호 `12`).
`/` 다음에 **숫자로 시작하고 바로 뒤에 `-`가 오는** 경우만 이슈 번호로 본다.
`fix/login-token-expiry`처럼 숫자가 없으면 이슈 번호가 없는 것이다.

이슈 번호가 없으면 변경 내용에 맞는 이슈를 새로 만들고, 그 번호를 PR 템플릿의
`{issue_number}` 자리에 넣는다.

### subject → 이슈 템플릿 매핑

브랜치 subject(또는 변경 성격)로 `.github/ISSUE_TEMPLATE`의 어떤 템플릿을
쓸지 정한다. 이슈 제목은 템플릿의 이모지 접두사 + 한글 요약으로 짓고, 본문은
템플릿의 `## 📌 Description`에 작업 내용을 한 줄 요약으로 채운다.

| subject | 제목 접두사 | 라벨 |
|---|---|---|
| `feat` | `✨ ` | `✨ feature` |
| `fix` | `🐛 ` | `🐛 bug/error` |
| `refactor` | `♻️ ` | `♻️ refactor` |
| `chore` | `⚙️ ` | `⚙️ chore` |
| `docs` | `📝 ` | `📝 documentation` |
| `test` | `✅ ` | `✅ test` |

## 작업 흐름

### 1. 사전 조건 확인

```bash
git branch --show-current
git fetch origin main
git rev-list --count origin/main..HEAD
gh auth status
```

`main` 브랜치이거나 올릴 커밋이 없으면 중단하고 보고한다. `gh` 미준비면
"gh 준비"를 안내하고 사용자 완료를 기다린다.

### 2. 변경 내용 파악

PR 본문과 이슈 내용을 정확히 쓰려면 무엇을·왜 바꿨는지 알아야 한다.
현재 대화 맥락(사용자 요청, 작업 의도, 진행 중 결정)을 1차 근거로 삼고,
실제 변경을 함께 본다.

```bash
git log origin/main..HEAD --oneline
git diff origin/main...HEAD --stat
```

`.claude` 등에 계획 파일이 있으면 참고하되, 별도 계획 파일이 없으면 대화
맥락과 커밋 로그/diff로 작업 의도와 결과를 정리한다.

### 3. 이슈 번호 확보

브랜치 이름에서 이슈 번호를 추출한다(이슈 번호 규칙 참고).

- **있으면** 그대로 `{issue_number}`로 사용한다.
- **없으면** subject로 이슈 템플릿을 골라 이슈를 생성한다. subject는 브랜치
  prefix로 판단하되 모호하면 변경 성격으로 추론한다.

```bash
gh issue create \
  --title "<이모지접두사><한글 요약>" \
  --label "<매핑된 라벨>" \
  --body "## 📌 Description
- <작업 내용 한 줄 요약>"
```

생성된 이슈 번호를 출력에서 확인해 `{issue_number}`로 쓴다. 라벨이 저장소에
없어 실패하면 `--label` 없이 한 번 더 시도한다.

### 4. 브랜치 push

현재 브랜치를 `origin`에 올린다. upstream이 없으면 함께 설정한다.

```bash
git push -u origin "$(git branch --show-current)"
```

### 5. PR 생성

이미 같은 브랜치의 열린 PR이 있는지 먼저 확인한다. 있으면 중복 생성하지
말고 그 PR URL을 보고하고 끝낸다.

```bash
gh pr view --json url,state 2>/dev/null
```

PR 제목은 팀 커밋 컨벤션과 동일하게 `{subject}: {content}` 한글 한 줄로 쓴다
(예: `feat: 유저 신규 API 구현`). 본문은 `.github/PULL_REQUEST_TEMPLATE.md`
양식을 **그대로** 따르고 각 섹션을 다음과 같이 채운다.

- `## 🌱 관련 이슈` → `- close #{issue_number}`
- `## 📌 작업 내용 및 특이사항` → 작업 의도와 구현 결과를 글머리표로 요약
- `## 📝 참고사항` → 기존 구현과 달라진 점, 사용자의 특별한 요구사항.
  없으면 `- 없음`
- `## 📚 기타` → 다음에 이어서 진행할 사항/후속 작업. 없으면 `- 없음`

```bash
gh pr create --base main --head "$(git branch --show-current)" \
  --title "<subject>: <content>" \
  --body "$(cat <<'EOF'
## 🌱 관련 이슈
- close #<issue_number>

## 📌 작업 내용 및 특이사항
- <작업 의도/구현 결과 요약>

## 📝 참고사항
- <특이사항 또는 없음>

## 📚 기타
- <후속 작업 또는 없음>
EOF
)"
```

### 6. 결과 보고

생성된(또는 기존) PR URL과 연결된 이슈 번호를 한 줄로 보고한다.

> ✅ PR 생성 완료 — #15 연결, https://github.com/n-ppang/BE-n-ppang/pull/16

## 예시

**예시 1 — 브랜치에 이슈 번호가 있는 경우**
- 브랜치: `feat/12-create-user-api`
- 추출 이슈 번호: `12` (새 이슈 생성하지 않음)
- 관련 이슈: `- close #12`
- PR 제목: `feat: 유저 신규 API 구현`

**예시 2 — 브랜치에 이슈 번호가 없는 경우**
- 브랜치: `fix/login-token-expiry`
- 이슈 번호 없음 → `🐛 bug/error` 라벨로 이슈 생성
  - 제목: `🐛 로그인 토큰 만료 검증 누락`
  - 본문: `## 📌 Description\n- 로그인 시 만료 토큰이 통과되던 버그 수정`
- 생성된 이슈 `#15` → 관련 이슈: `- close #15`
- PR 제목: `fix: 로그인 토큰 만료 검증 누락 수정`

**예시 3 — 이미 PR이 있는 경우**
- `gh pr view`로 열린 PR 확인됨 → 새로 만들지 않고 기존 PR URL 보고