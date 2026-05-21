package com.hongik.benppang.domain.comment.api;

import com.hongik.benppang.domain.comment.dto.request.CommentCreateRequest;
import com.hongik.benppang.domain.comment.dto.response.CommentCreateResponse;
import com.hongik.benppang.domain.comment.dto.response.CommentListResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Comment", description = "댓글 API")
@RestController
@RequestMapping("/posts/{postId}/comments")
public class CommentController {

    @Operation(summary = "특정 게시글의 댓글 목록 조회")
    @GetMapping
    public ResponseEntity<List<CommentListResponse>> getComments(@PathVariable Long postId) {
        CommentListResponse.Author author = new CommentListResponse.Author(2L, "길동길동");
        return ResponseEntity.ok(List.of(
                CommentListResponse.of(1L, "원산지가 어디인가요?", author, null, LocalDateTime.parse("2026-05-13T12:10:00"))));
    }

    @Operation(summary = "댓글 작성")
    @PreAuthorize("hasAuthority('APPROVED') or hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CommentCreateResponse> createComment(
            @PathVariable Long postId, @Valid @RequestBody CommentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(CommentCreateResponse.of(1L));
    }
}
