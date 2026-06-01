# API_SPEC.md

이 문서는 프로젝트의 API 명세서입니다.

---

## 1. 인증 (Auth)

### 1.1 회원가입

- **Method & Endpoint**: `POST /auth/signup`
- **Request Body**:

```
{
  "dormitory": "제2기숙사",
  "roomNumber": "101호",
  "studentId": "C123456",
  "name": "홍길동",
  "nickname": "길동쓰",
  "password": "securePassword123!"
}
```

- **Response (201 Created)**:

```
{
  "userId": 1,
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5c..."
}
```

### 1.2 학번 중복 검증

- **Method & Endpoint**: `POST /auth/check-student-id`
- **Request Body**:

```
{
  "studentId": "C123456"
}
```

- **Response (200 OK)**:

```
{
  "isAvailable": true
}
```

### 1.3 닉네임 중복 검증

- **Method & Endpoint**: `POST /auth/check-nickname`
- **Request Body**:

```
{
  "nickname": "길동쓰"
}
```

- **Response (200 OK)**:

```
{
  "isAvailable": true
}
```

### 1.4 로그인

- **Method & Endpoint**: `POST /auth/login`
- **Request Body**:

```
{
  "studentId": "C123456",
  "password": "securePassword123!"
}
```

- **Response (200 OK)**:

```
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5c..."
}
```

## 2. 회원 (User & My Page)

### 2.1 내 정보 조회

- **Method & Endpoint**: `GET /users/me`
- **Response (200 OK)**

```
{
  "userId": 1,
  "studentId": "C123456",
  "name": "홍길동",
  "nickname": "길동쓰",
  "dormitory": "제2기숙사",
  "roomNumber": "101호",
  "role": "ROLE_USER",
  "verificationStatus": "APPROVED"
}
```

### 2.2 내 정보 수정

- **Method & Endpoint**: `PUT /users/me`
- **Request Body**:

```
{
  "nickname": "새로운닉네임",
  "currentPassword": "securePassword123!"
  "newPassword": "newSecurePassword123!"
}
```

- **Response (200 OK)**: *(Empty Body)*

### 2.3 내가 작성한 구매 게시글 목록 조회

- **Method & Endpoint**: `GET /users/me/posts`
- **Response (200 OK)**:

```
[
  {
    "postId": 1,
    "title": "햇반 24개입 공동구매",
    "status": "IN_PROGRESS",
    "totalPrice": 24000,
    "pricePerPerson": 8000,
    "currentParticipants": 3,
    "maxParticipants": 4,
    "createdAt": "2026-05-13T12:00:00"
  }
]
```

### 2.4 내가 참여한 구매 게시글 목록 조회

- **Method & Endpoint**: `GET /users/me/participations`
- **Response (200 OK)**:

```
[
  {
    "postId": 2,
    "title": "물티슈 10팩 나눔합니다",
    "status": "CLOSED",
    "totalPrice": 16000,
    "pricePerPerson": 8000,
    "currentParticipants": 2,
    "maxParticipants": 2,
    "createdAt": "2026-05-12T15:30:00"
  }
]
```

## 3. 기숙사 인증 (Verification)

### 3.1 기숙사 인증 요청 (유저용)

- **Method & Endpoint**: `POST /verifications`
- **Request Body**:

```
{
  "imageUrl": "https://s3.bucket.url/images/verify.png"
}
```

- **Response (201 Created)**:

```
{
  "verificationId": 1
}
```

### 3.2 기숙사 인증 요청 승인 처리 (어드민)

- **Method & Endpoint**: `POST /admin/verifications/{verificationId}/approve`
- **Request Body**: *(Empty)*
- **Response (200 OK)**: *(Empty Body)*

### 3.3 기숙사 인증 요청 거절 처리 (어드민)

- **Method & Endpoint**: `POST /admin/verifications/{verificationId}/reject`
- **Request Body**:

```
{
  "rejectReason": "호수 정보가 보이지 않습니다. 다시 캡쳐해주세요."
}
```

- **Response (200 OK)**: *(Empty Body)*

### 3.4 기숙사 인증 요청 목록 조회 (어드민)

- **Method & Endpoint**: `GET /admin/verifications`
- **Query Parameter**: `?status=PENDING&page=0&size=20`
  - `status`: 선택, 생략 시 전체 조회. 값: `PENDING` | `APPROVED` | `REJECTED`
  - `page`, `size`: 선택, 페이징. 정렬은 항상 최신순(`createdAt desc`) 고정이며 정렬 파라미터는 무시된다.
- **설명**: 어드민이 검토를 위해 기숙사 인증 요청 목록을 최신순으로 조회한다. 각 항목은 신청자 정보와 증빙 이미지를 포함한다.
- **Response (200 OK)**:

```
{
  "content": [
    {
      "verificationId": 1,
      "imageUrl": "https://s3.bucket.url/images/verify.png",
      "status": "PENDING",
      "rejectReason": null,
      "createdAt": "2026-05-13T12:00:00",
      "user": {
        "userId": 1,
        "studentId": "C123456",
        "name": "홍길동",
        "nickname": "길동쓰",
        "dormitory": "제2기숙사",
        "roomNumber": "101호"
      }
    }
  ],
  "pageNumber": 0,
  "totalPages": 5,
  "totalElements": 100
}
```

## 4. 공동구매 게시글 (Post)

### 4.1 진행 중인 구매 목록 조회

- **Method & Endpoint**: `GET /posts`
- **Query Parameter**: `?page=0&size=20&sort=createdAt,desc`
- **Response (200 OK)**:

```
{
  "content": [
    {
      "postId": 1,
      "title": "햇반 24개입 공동구매",
      "thumbnailUrl": "https://s3.url/hetbahn.jpg",
      "totalPrice": 24000,
      "pricePerPerson": 8000,
      "currentParticipants": 3,
      "maxParticipants": 4,
      "likeCount": 5,
      "status": "IN_PROGRESS",
      "createdAt": "2026-05-13T12:00:00"
    }
  ],
  "pageNumber": 0,
  "totalPages": 5,
  "totalElements": 100
}
```

### 4.2 구매 게시글 생성

- **Method & Endpoint**: `POST /posts`
- **Request Body**:

```
{
  "title": "햇반 24개입 공동구매",
  "content": "같이 구매해서 나눌 분 찾습니다.",
  "thumbnailUrl": "https://s3.url/hetbahn.jpg",
  "totalPrice": 24000,
  "maxParticipants": 4
}
```

- **Response (201 Created)**:

```
{
  "postId": 1
}
```

### 4.3 구매 게시글 상세 조회

- **Method & Endpoint**: `GET /posts/{postId}`
- **Response (200 OK)**:

```
{
  "postId": 1,
  "title": "햇반 24개입 공동구매",
  "content": "같이 구매해서 나눌 분 찾습니다.",
  "thumbnailUrl": "https://s3.url/hetbahn.jpg",
  "totalPrice": 24000,
  "pricePerPerson": 8000,
  "currentParticipants": 3,
  "maxParticipants": 4,
  "status": "IN_PROGRESS",
  "author": {
    "userId": 1,
    "nickname": "길동쓰",
    "roomNumber": "101호"
  },
  "createdAt": "2026-05-13T12:00:00"
}
```

### 4.4 구매 게시글 수정

- **Method & Endpoint**: `PUT /posts/{postId}`
- **설명**: 멱등하게 작동하므로 수정 가능한 모든 필드를 받습니다. (요구사항: 제목, 내용, 사진, 마감 인원)
- **Request Body**:

```
{
  "title": "수정된 햇반 24개입 공동구매",
  "content": "내용을 좀 바꿨습니다.",
  "thumbnailUrl": "https://s3.url/hetbahn_new.jpg",
  "maxParticipants": 5
}
```

- **Response (200 OK)**: *(Empty Body)*

### 4.5 구매 게시글 삭제

- **Method & Endpoint**: `DELETE /posts/{postId}`
- **Response (204 No Content)**: *(Empty Body)*

### 4.6 공동구매 수동 마감 처리

- **Method & Endpoint**: `POST /posts/{postId}/close`
- **Request Body**:

```
{
  "openChatLink": "https://open.kakao.com/o/sometoken"
}
```

- **Response (200 OK)**: *(Empty Body)*

## 5. 구매 참여 (Participation)

### 5.1 공동구매 참여

- **Method & Endpoint**: `POST /posts/{postId}/participations`
- **Request Body**: *(Empty)*
- **Response (201 Created)**:

```
{
  "participationId": 1
}
```

### 5.2 공동구매 참여 취소

- **Method & Endpoint**: `DELETE /posts/{postId}/participations`
- **Response (204 No Content)**: *(Empty Body)*

## 6. 댓글 (Comment)

### 6.1 특정 게시글의 댓글 목록 조회

- **Method & Endpoint**: `GET /posts/{postId}/comments`
- **Response (200 OK)**:

```
[
  {
    "commentId": 1,
    "content": "원산지가 어디인가요?",
    "author": {
      "userId": 2,
      "nickname": "길동길동"
    },
    "taggedUser": null,
    "createdAt": "2026-05-13T12:10:00"
  }
]
```

### 6.2 댓글 작성

- **Method & Endpoint**: `POST /posts/{postId}/comments`
- **Request Body**:

```
{
  "content": "@길동길동 국산입니다.",
  "taggedUserId": 2
}
```

- **Response (201 Created)**:

```
{
  "commentId": 1
}
```

### 6.3 댓글 삭제

- **Method & Endpoint**: `DELETE /posts/{postId}/comments/{commentId}`
- **설명**: 댓글 작성자 본인만 삭제할 수 있다.
- **Response (204 No Content)**: *(Empty Body)*

## 7. 좋아요 (Like)

### 7.1 게시글 좋아요

- **Method & Endpoint**: `POST /posts/{postId}/likes`
- **Request Body**: *(Empty)*
- **Response (201 Created)**:

```
{
  "likeId": 1
}
```

### 7.2 게시글 좋아요 취소

- **Method & Endpoint**: `DELETE /posts/{postId}/likes`
- **Response (204 No Content)**: *(Empty Body)*

## 8. 유통기한 임박 제품 나눔 (Share)

> 유통기한이 임박한 제품을 다른 기숙사생에게 나누기 위한 별도 게시판이다. 공동구매 게시글과 달리 참여·좋아요·댓글·가격 개념이 없으며, 저장 정보는 제목·내용·유통기한(날짜)·사진뿐이다.

### 8.1 나눔 목록 조회

- **Method & Endpoint**: `GET /shares`
- **Query Parameter**: `?page=0&size=20&sort=createdAt,desc`
- **Response (200 OK)**:

```
{
  "content": [
    {
      "shareId": 1,
      "title": "유통기한 임박 우유 나눔",
      "imageUrl": "https://s3.url/milk.jpg",
      "expirationDate": "2026-06-05",
      "createdAt": "2026-05-31T12:00:00"
    }
  ],
  "pageNumber": 0,
  "totalPages": 5,
  "totalElements": 100
}
```

### 8.2 나눔 글 생성

- **Method & Endpoint**: `POST /shares`
- **Request Body**:

```
{
  "title": "유통기한 임박 우유 나눔",
  "content": "내일까지 드실 분 가져가세요.",
  "imageUrl": "https://s3.url/milk.jpg",
  "expirationDate": "2026-06-05"
}
```

- **설명**: `expirationDate`는 시간 없이 날짜만 받는다. (`yyyy-MM-dd`)
- **Response (201 Created)**:

```
{
  "shareId": 1
}
```

### 8.3 나눔 상세 조회

- **Method & Endpoint**: `GET /shares/{shareId}`
- **Response (200 OK)**:

```
{
  "shareId": 1,
  "title": "유통기한 임박 우유 나눔",
  "content": "내일까지 드실 분 가져가세요.",
  "imageUrl": "https://s3.url/milk.jpg",
  "expirationDate": "2026-06-05",
  "author": {
    "userId": 1,
    "nickname": "길동쓰",
    "roomNumber": "101호"
  },
  "createdAt": "2026-05-31T12:00:00"
}
```

### 8.4 나눔 글 수정

- **Method & Endpoint**: `PUT /shares/{shareId}`
- **설명**: 멱등하게 작동하므로 수정 가능한 모든 필드를 받는다. (제목, 내용, 사진, 유통기한)
- **Request Body**:

```
{
  "title": "유통기한 임박 우유 나눔(수정)",
  "content": "오늘 저녁까지 가능합니다.",
  "imageUrl": "https://s3.url/milk_new.jpg",
  "expirationDate": "2026-06-04"
}
```

- **Response (200 OK)**: *(Empty Body)*

### 8.5 나눔 글 삭제

- **Method & Endpoint**: `DELETE /shares/{shareId}`
- **Response (204 No Content)**: *(Empty Body)*