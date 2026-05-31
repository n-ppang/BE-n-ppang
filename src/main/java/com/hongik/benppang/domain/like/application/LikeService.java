package com.hongik.benppang.domain.like.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.like.dao.LikeRepository;
import com.hongik.benppang.domain.like.domain.Like;
import com.hongik.benppang.domain.like.dto.response.LikeCreateResponse;
import com.hongik.benppang.domain.post.dao.PostRepository;
import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.util.UserUtil;
import com.hongik.benppang.global.exception.CustomException;
import com.hongik.benppang.global.lock.DistributedLock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserUtil userUtil;

    @DistributedLock(key = "'post:like:' + #postId")
    @Transactional
    public LikeCreateResponse like(Long postId) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));

        if (likeRepository.existsByPost_IdAndUser_Id(postId, currentUser.getId())) {
            throw CustomException.from(LIKE_ALREADY_EXISTS);
        }

        post.increaseLikeCount();
        postRepository.save(post);

        Like like = Like.create(post, currentUser);
        likeRepository.save(like);

        log.info("게시글 좋아요: postId={}, userId={}", postId, currentUser.getId());
        return LikeCreateResponse.of(like.getId());
    }

    @DistributedLock(key = "'post:like:' + #postId")
    @Transactional
    public void unlike(Long postId) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        Like like = likeRepository
                .findByPost_IdAndUser_Id(postId, currentUser.getId())
                .orElseThrow(() -> CustomException.from(LIKE_NOT_FOUND));

        post.decreaseLikeCount();
        postRepository.save(post);
        likeRepository.delete(like);

        log.info("게시글 좋아요 취소: postId={}, userId={}", postId, currentUser.getId());
    }
}
