package com.hongik.benppang.domain.post.api;

import com.hongik.benppang.domain.post.dto.request.PostCloseRequest;
import com.hongik.benppang.domain.post.dto.request.PostCreateRequest;
import com.hongik.benppang.domain.post.dto.request.PostUpdateRequest;
import com.hongik.benppang.domain.post.dto.response.PostCreateResponse;
import com.hongik.benppang.domain.post.dto.response.PostDetailResponse;
import com.hongik.benppang.domain.post.dto.response.PostListResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Post", description = "공동구매 게시글 API")
@RestController
@RequestMapping("/posts")
public class PostController {

    @Operation(summary = "진행 중인 구매 목록 조회")
    @GetMapping
    public ResponseEntity<PostListResponse> getPosts(Pageable pageable) {
        PostListResponse.Item item = new PostListResponse.Item(
                1L,
                "햇반 24개입 공동구매",
                "https://s3.url/hetbahn.jpg",
                24000L,
                8000L,
                3,
                4,
                5,
                "IN_PROGRESS",
                LocalDateTime.parse("2026-05-13T12:00:00"));
        return ResponseEntity.ok(PostListResponse.of(List.of(item), 0, 5, 100L));
    }

    @Operation(summary = "구매 게시글 생성")
    @PreAuthorize("hasAuthority('APPROVED') or hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<PostCreateResponse> createPost(@Valid @RequestBody PostCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(PostCreateResponse.of(1L));
    }

    @Operation(summary = "구매 게시글 상세 조회")
    @GetMapping("/{postId}")
    public ResponseEntity<PostDetailResponse> getPost(@PathVariable Long postId) {
        PostDetailResponse.Author author = new PostDetailResponse.Author(1L, "길동쓰", "101호");
        return ResponseEntity.ok(PostDetailResponse.of(
                1L,
                "햇반 24개입 공동구매",
                "같이 구매해서 나눌 분 찾습니다.",
                "https://s3.url/hetbahn.jpg",
                24000L,
                8000L,
                3,
                4,
                "IN_PROGRESS",
                author,
                LocalDateTime.parse("2026-05-13T12:00:00")));
    }

    @Operation(summary = "구매 게시글 수정")
    @PreAuthorize("hasAuthority('APPROVED') or hasRole('ADMIN')")
    @PutMapping("/{postId}")
    public ResponseEntity<Void> updatePost(@PathVariable Long postId, @Valid @RequestBody PostUpdateRequest request) {
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "구매 게시글 삭제")
    @PreAuthorize("hasAuthority('APPROVED') or hasRole('ADMIN')")
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId) {
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "공동구매 수동 마감 처리")
    @PreAuthorize("hasAuthority('APPROVED') or hasRole('ADMIN')")
    @PostMapping("/{postId}/close")
    public ResponseEntity<Void> closePost(@PathVariable Long postId, @Valid @RequestBody PostCloseRequest request) {
        return ResponseEntity.ok().build();
    }
}
