package com.hongik.benppang.domain.post.api;

import com.hongik.benppang.domain.post.application.PostService;
import com.hongik.benppang.domain.post.dto.request.PostCloseRequest;
import com.hongik.benppang.domain.post.dto.request.PostCreateRequest;
import com.hongik.benppang.domain.post.dto.request.PostUpdateRequest;
import com.hongik.benppang.domain.post.dto.response.PostCreateResponse;
import com.hongik.benppang.domain.post.dto.response.PostDetailResponse;
import com.hongik.benppang.domain.post.dto.response.PostListResponse;
import com.hongik.benppang.global.auth.util.UserUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final UserUtil userUtil;

    @Operation(summary = "진행 중인 구매 목록 조회")
    @GetMapping
    public ResponseEntity<PostListResponse> getPosts(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(postService.getPosts(pageable));
    }

    @Operation(summary = "구매 게시글 생성")
    @PostMapping
    public ResponseEntity<PostCreateResponse> createPost(@Valid @RequestBody PostCreateRequest request) {
        Long authorId = userUtil.getCurrentUser().getUserId();
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(request, authorId));
    }

    @Operation(summary = "구매 게시글 상세 조회")
    @GetMapping("/{postId}")
    public ResponseEntity<PostDetailResponse> getPost(@PathVariable Long postId) {
        return ResponseEntity.ok(postService.getPost(postId));
    }

    @Operation(summary = "구매 게시글 수정")
    @PutMapping("/{postId}")
    public ResponseEntity<Void> updatePost(@PathVariable Long postId, @Valid @RequestBody PostUpdateRequest request) {
        Long userId = userUtil.getCurrentUser().getUserId();
        postService.updatePost(postId, request, userId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "구매 게시글 삭제")
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId) {
        Long userId = userUtil.getCurrentUser().getUserId();
        postService.deletePost(postId, userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "공동구매 수동 마감 처리")
    @PostMapping("/{postId}/close")
    public ResponseEntity<Void> closePost(@PathVariable Long postId, @Valid @RequestBody PostCloseRequest request) {
        Long userId = userUtil.getCurrentUser().getUserId();
        postService.closePost(postId, request, userId);
        return ResponseEntity.ok().build();
    }
}
