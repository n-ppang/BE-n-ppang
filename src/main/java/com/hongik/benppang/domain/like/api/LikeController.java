package com.hongik.benppang.domain.like.api;

import com.hongik.benppang.domain.like.application.LikeService;
import com.hongik.benppang.domain.like.dto.response.LikeCreateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Like", description = "게시글 좋아요 API")
@RestController
@RequestMapping("/posts/{postId}/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @Operation(summary = "게시글 좋아요")
    @PostMapping
    public ResponseEntity<LikeCreateResponse> like(@PathVariable Long postId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(likeService.like(postId));
    }

    @Operation(summary = "게시글 좋아요 취소")
    @DeleteMapping
    public ResponseEntity<Void> unlike(@PathVariable Long postId) {
        likeService.unlike(postId);
        return ResponseEntity.noContent().build();
    }
}
