package com.hongik.benppang.domain.post.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.post.dao.PostRepository;
import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.post.domain.PostStatus;
import com.hongik.benppang.domain.post.dto.request.PostCloseRequest;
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
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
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
                request.maxParticipants());
        postRepository.save(post);
        log.info("게시글 생성: postId={}, authorId={}", post.getId(), author.getId());
        return PostCreateResponse.of(post.getId());
    }

    @Transactional(readOnly = true)
    public PostListResponse getPosts(Pageable pageable) {
        Page<Post> page = postRepository.findAllByStatus(PostStatus.IN_PROGRESS, pageable);
        return PostListResponse.of(
                page.getContent().stream().map(this::toListItem).toList(),
                page.getNumber(),
                page.getTotalPages(),
                page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public PostDetailResponse getPost(Long postId) {
        Post post = postRepository.findByIdFetch(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        User author = post.getAuthor();
        return PostDetailResponse.of(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getThumbnailUrl(),
                post.getTotalPrice(),
                post.getPricePerPerson(),
                post.getCurrentParticipants(),
                post.getMaxParticipants(),
                post.getStatus().name(),
                new PostDetailResponse.Author(author.getId(), author.getNickname(), author.getRoomNumber()),
                post.getCreatedAt());
    }

    @Transactional
    public void updatePost(Long postId, PostUpdateRequest request) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        post.validateOwnedBy(currentUser.getId());
        post.update(request.title(), request.content(), request.thumbnailUrl(), request.maxParticipants());
    }

    @Transactional
    public void deletePost(Long postId) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        post.validateOwnedBy(currentUser.getId());
        post.validateDeletable();
        postRepository.delete(post);
        log.info("게시글 삭제: postId={}, userId={}", postId, currentUser.getId());
    }

    @Transactional
    public void closePost(Long postId, PostCloseRequest request) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        post.validateOwnedBy(currentUser.getId());
        post.close(request.openChatLink());
        log.info("게시글 마감: postId={}, userId={}", postId, currentUser.getId());
    }

    private PostListResponse.Item toListItem(Post post) {
        return new PostListResponse.Item(
                post.getId(),
                post.getTitle(),
                post.getThumbnailUrl(),
                post.getTotalPrice(),
                post.getPricePerPerson(),
                post.getCurrentParticipants(),
                post.getMaxParticipants(),
                0,
                post.getStatus().name(),
                post.getCreatedAt());
    }
}
