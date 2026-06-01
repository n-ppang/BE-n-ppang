package com.hongik.benppang.domain.comment.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.comment.dao.CommentRepository;
import com.hongik.benppang.domain.comment.domain.Comment;
import com.hongik.benppang.domain.comment.dto.request.CommentCreateRequest;
import com.hongik.benppang.domain.comment.dto.response.CommentCreateResponse;
import com.hongik.benppang.domain.comment.dto.response.CommentListResponse;
import com.hongik.benppang.domain.post.dao.PostRepository;
import com.hongik.benppang.domain.post.domain.Post;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.util.UserUtil;
import com.hongik.benppang.global.exception.CustomException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final UserUtil userUtil;

    @Transactional
    public CommentCreateResponse createComment(Long postId, CommentCreateRequest request) {
        User author = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));
        User taggedUser = resolveTaggedUser(request.taggedUserId());

        Comment comment = Comment.create(post, author, taggedUser, request.content());
        commentRepository.save(comment);
        log.info("댓글 작성: commentId={}, postId={}, authorId={}", comment.getId(), postId, author.getId());
        return CommentCreateResponse.of(comment.getId());
    }

    @Transactional
    public void deleteComment(Long postId, Long commentId) {
        User currentUser = userUtil.getCurrentUser();
        Comment comment = commentRepository
                .findByIdAndPost_Id(commentId, postId)
                .orElseThrow(() -> CustomException.from(COMMENT_NOT_FOUND));
        comment.validateOwnedBy(currentUser.getId());

        commentRepository.delete(comment);
        log.info("댓글 삭제 완료: commentId={}, postId={}, userId={}", commentId, postId, currentUser.getId());
    }

    @Transactional(readOnly = true)
    public List<CommentListResponse> getComments(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw CustomException.from(POST_NOT_FOUND);
        }
        return commentRepository.findAllByPostIdFetch(postId).stream()
                .map(CommentListResponse::from)
                .toList();
    }

    private User resolveTaggedUser(Long taggedUserId) {
        if (taggedUserId == null) {
            return null;
        }
        return userRepository.findById(taggedUserId).orElseThrow(() -> CustomException.from(USER_NOT_FOUND));
    }
}
