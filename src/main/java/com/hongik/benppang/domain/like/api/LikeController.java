package com.hongik.benppang.domain.like.api;

import com.hongik.benppang.domain.like.dto.response.LikeCreateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Like", description = "게시글 좋아요 API")
@RestController
@RequestMapping("/posts/{postId}/likes")
public class LikeController {

    @Operation(summary = "게시글 좋아요")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public LikeCreateResponse like(@PathVariable Long postId) {
        return LikeCreateResponse.of(1L);
    }

    @Operation(summary = "게시글 좋아요 취소")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping
    public void unlike(@PathVariable Long postId) {}
}
