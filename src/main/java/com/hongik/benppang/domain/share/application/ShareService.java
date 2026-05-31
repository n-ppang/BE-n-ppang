package com.hongik.benppang.domain.share.application;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.share.dao.ShareRepository;
import com.hongik.benppang.domain.share.domain.Share;
import com.hongik.benppang.domain.share.dto.request.ShareCreateRequest;
import com.hongik.benppang.domain.share.dto.request.ShareUpdateRequest;
import com.hongik.benppang.domain.share.dto.response.ShareCreateResponse;
import com.hongik.benppang.domain.share.dto.response.ShareDetailResponse;
import com.hongik.benppang.domain.share.dto.response.ShareListResponse;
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
public class ShareService {

    private final ShareRepository shareRepository;
    private final UserUtil userUtil;

    @Transactional
    public ShareCreateResponse createShare(ShareCreateRequest request) {
        User author = userUtil.getCurrentUser();
        Share share =
                Share.create(author, request.title(), request.content(), request.imageUrl(), request.expirationDate());
        shareRepository.save(share);
        log.info("나눔 게시글 생성: shareId={}, authorId={}", share.getId(), author.getId());
        return ShareCreateResponse.of(share.getId());
    }

    @Transactional(readOnly = true)
    public ShareListResponse getShares(Pageable pageable) {
        Pageable latestFirst = PageRequest.of(
                pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Share> page = shareRepository.findAll(latestFirst);
        return ShareListResponse.of(page.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public ShareDetailResponse getShare(Long shareId) {
        Share share = shareRepository.findByIdFetch(shareId).orElseThrow(() -> CustomException.from(SHARE_NOT_FOUND));
        return ShareDetailResponse.of(share, share.getAuthor());
    }

    @Transactional
    public void updateShare(Long shareId, ShareUpdateRequest request) {
        User currentUser = userUtil.getCurrentUser();
        Share share = shareRepository.findById(shareId).orElseThrow(() -> CustomException.from(SHARE_NOT_FOUND));
        share.validateOwnedBy(currentUser.getId());

        share.update(request.title(), request.content(), request.imageUrl(), request.expirationDate());
        shareRepository.save(share);
        log.info("나눔 게시글 수정 성공: shareId={}", share.getId());
    }

    @Transactional
    public void deleteShare(Long shareId) {
        User currentUser = userUtil.getCurrentUser();
        Share share = shareRepository.findById(shareId).orElseThrow(() -> CustomException.from(SHARE_NOT_FOUND));
        share.validateOwnedBy(currentUser.getId());

        shareRepository.delete(share);
        log.info("나눔 게시글 삭제 완료: shareId={}, userId={}", shareId, currentUser.getId());
    }
}
