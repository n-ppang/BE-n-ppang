package com.hongik.benppang.domain.participation.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.participation.dao.ParticipationRepository;
import com.hongik.benppang.domain.participation.domain.Participation;
import com.hongik.benppang.domain.participation.dto.response.ParticipationCreateResponse;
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
public class ParticipationService {

    private final ParticipationRepository participationRepository;
    private final PostRepository postRepository;
    private final UserUtil userUtil;

    @DistributedLock(key = "'post:participate:' + #postId")
    @Transactional
    public ParticipationCreateResponse participate(Long postId) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));

        if (post.isAuthor(currentUser.getId())
                || participationRepository.existsByPost_IdAndUser_Id(postId, currentUser.getId())) {
            throw CustomException.from(PARTICIPATION_ALREADY_EXISTS);
        }

        post.increaseParticipants();
        postRepository.save(post);

        Participation participation = Participation.create(post, currentUser);
        participationRepository.save(participation);

        log.info("공동구매 참여: postId={}, userId={}", postId, currentUser.getId());
        return ParticipationCreateResponse.of(participation.getId());
    }

    @DistributedLock(key = "'post:participate:' + #postId")
    @Transactional
    public void cancelParticipation(Long postId) {
        User currentUser = userUtil.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> CustomException.from(POST_NOT_FOUND));

        post.decreaseParticipants();
        postRepository.save(post);

        Participation participation = participationRepository
                .findByPost_IdAndUser_Id(postId, currentUser.getId())
                .orElseThrow(() -> CustomException.from(PARTICIPATION_NOT_FOUND));
        participationRepository.delete(participation);

        log.info("공동구매 참여 취소: postId={}, userId={}", postId, currentUser.getId());
    }
}
