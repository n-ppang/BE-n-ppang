package com.hongik.benppang.domain.post.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.comment.dao.CommentRepository;
import com.hongik.benppang.domain.like.dao.LikeRepository;
import com.hongik.benppang.domain.participation.dao.ParticipationRepository;
import com.hongik.benppang.domain.post.dao.PostRepository;
import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.post.domain.PostStatus;
import com.hongik.benppang.domain.post.dto.request.PostCreateRequest;
import com.hongik.benppang.domain.post.dto.request.PostUpdateRequest;
import com.hongik.benppang.domain.post.dto.response.PostCreateResponse;
import com.hongik.benppang.domain.post.dto.response.PostDetailResponse;
import com.hongik.benppang.domain.post.dto.response.PostListResponse;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.util.UserUtil;
import com.hongik.benppang.global.exception.CustomException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;
    private final ParticipationRepository participationRepository;
    private final UserUtil userUtil;

    @Transactional
    public PostCreateResponse createPost(PostCreateRequest request) {
        User author = userUtil.getCurrentUser();
        Post post = Post.create(
                author,
                request.title(),
                request.content(),
                request.thumbnailUrl(),
                request.totalPrice(),
                request.maxParticipants(),
                request.openChatLink());
        postRepository.save(post);
        log.info("게시글 생성: postId={}, authorId={}", post.getId(), author.getId());
        return PostCreateResponse.of(post.getId());
    }

    @Transactional(readOnly = true)
    public PostListResponse getPosts(Pageable pageable) {
        Pageable latestFirst = PageRequest.of(
                pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> page = postRepository.findAllByStatus(PostStatus.IN_PROGRESS, latestFirst);
        return PostListResponse.of(page.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public PostDetailResponse getPost(Long postId) {
        Post post = postRepository.findByIdFetch(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        User author = post.getAuthor();
        boolean isParticipate = userUtil.findCurrentUser()
                .map(currentUser -> post.isAuthor(currentUser.getId())
                        || participationRepository.existsByPost_IdAndUser_Id(postId, currentUser.getId()))
                .orElse(false);
        return PostDetailResponse.of(post, author, isParticipate);
    }

    @Transactional
    public void updatePost(Long postId, PostUpdateRequest request) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        post.validateOwnedBy(currentUser.getId());

        post.update(
                request.title(),
                request.content(),
                request.thumbnailUrl(),
                request.totalPrice(),
                request.maxParticipants());
        postRepository.save(post);
        log.info("게시글 수정 성공: postId={}", post.getId());
    }

    @Transactional
    public void deletePost(Long postId) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        post.validateOwnedBy(currentUser.getId());
        post.validateDeletable();

        likeRepository.deleteAllByPost_Id(postId);
        commentRepository.deleteAllByPost_Id(postId);
        postRepository.delete(post);
        log.info("게시글 삭제 완료: postId={}, userId={}", postId, currentUser.getId());
    }

    @Transactional
    public void closePost(Long postId) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        post.validateOwnedBy(currentUser.getId());

        post.close();
        postRepository.save(post);
        log.info("게시글 마감: postId={}, userId={}", postId, currentUser.getId());
    }
}
