package com.hongik.benppang.domain.share.application;

import static com.hongik.benppang.config.constant.TestShareConstant.*;
import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.share.dao.ShareRepository;
import com.hongik.benppang.domain.share.domain.Share;
import com.hongik.benppang.domain.share.dto.request.ShareCreateRequest;
import com.hongik.benppang.domain.share.dto.request.ShareUpdateRequest;
import com.hongik.benppang.domain.share.dto.response.ShareCreateResponse;
import com.hongik.benppang.domain.share.dto.response.ShareDetailResponse;
import com.hongik.benppang.domain.share.dto.response.ShareListResponse;
import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import java.time.LocalDate;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class ShareServiceTest extends BaseIntegrationTest {

    @Autowired
    private ShareService shareService;

    @Autowired
    private ShareRepository shareRepository;

    @Autowired
    private UserRepository userRepository;

    @Nested
    class 나눔_게시글을_생성할_때 {

        @Test
        void 정상_요청이면_나눔_게시글이_저장되고_shareId가_반환된다() {
            User author = saveUserAndLogin();
            ShareCreateRequest request = createRequest();

            ShareCreateResponse response = shareService.createShare(request);

            assertThat(response.shareId()).isNotNull();
            Share saved = shareRepository.findById(response.shareId()).orElseThrow();
            assertThat(saved.getAuthorId()).isEqualTo(author.getId());
            assertThat(saved.getTitle()).isEqualTo(TITLE);
            assertThat(saved.getContent()).isEqualTo(CONTENT);
            assertThat(saved.getImageUrl()).isEqualTo(IMAGE_URL);
            assertThat(saved.getExpirationDate()).isEqualTo(EXPIRATION_DATE);
        }
    }

    @Nested
    class 나눔_게시글_목록을_조회할_때 {

        @Test
        void 페이지_정보에_맞춰_최신순으로_페이징된_결과가_반환된다() {
            saveUserAndLogin();
            for (int i = 0; i < 3; i++) {
                shareService.createShare(createRequest());
            }
            Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "createdAt"));

            ShareListResponse response = shareService.getShares(pageable);

            assertThat(response.totalElements()).isEqualTo(3L);
            assertThat(response.totalPages()).isEqualTo(2);
            assertThat(response.pageNumber()).isEqualTo(0);
            assertThat(response.content()).hasSize(2);
        }

        @Test
        void 정렬_파라미터가_비정상이어도_오류없이_페이징_결과가_반환된다() {
            saveUserAndLogin();
            for (int i = 0; i < 3; i++) {
                shareService.createShare(createRequest());
            }
            Pageable invalidSort = PageRequest.of(0, 2, Sort.by("[]"));

            ShareListResponse response = shareService.getShares(invalidSort);

            assertThat(response.totalElements()).isEqualTo(3L);
            assertThat(response.totalPages()).isEqualTo(2);
            assertThat(response.content()).hasSize(2);
        }
    }

    @Nested
    class 나눔_게시글_상세를_조회할_때 {

        @Test
        void 존재하는_게시글이면_작성자_정보_포함해_반환된다() {
            User author = saveUserAndLogin();
            ShareCreateResponse created = shareService.createShare(createRequest());

            ShareDetailResponse response = shareService.getShare(created.shareId());

            assertThat(response.shareId()).isEqualTo(created.shareId());
            assertThat(response.title()).isEqualTo(TITLE);
            assertThat(response.content()).isEqualTo(CONTENT);
            assertThat(response.imageUrl()).isEqualTo(IMAGE_URL);
            assertThat(response.expirationDate()).isEqualTo(EXPIRATION_DATE);
            assertThat(response.author().userId()).isEqualTo(author.getId());
            assertThat(response.author().nickname()).isEqualTo(NICKNAME);
            assertThat(response.author().roomNumber()).isEqualTo(ROOM_NUMBER);
            assertThat(response.createdAt()).isNotNull();
        }

        @Test
        void 존재하지_않는_shareId면_SHARE_NOT_FOUND_예외가_발생한다() {
            Long missingShareId = 9999L;

            assertThatThrownBy(() -> shareService.getShare(missingShareId))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(SHARE_NOT_FOUND);
        }
    }

    @Nested
    class 나눔_게시글을_수정할_때 {

        @Test
        void 작성자가_호출하면_제목_내용_사진_유통기한이_변경된다() {
            saveUserAndLogin();
            ShareCreateResponse created = shareService.createShare(createRequest());
            LocalDate newExpirationDate = LocalDate.of(2026, 6, 4);
            ShareUpdateRequest update =
                    new ShareUpdateRequest("수정 제목", "수정 내용", "https://s3.url/new.jpg", newExpirationDate);

            shareService.updateShare(created.shareId(), update);

            Share updated = shareRepository.findById(created.shareId()).orElseThrow();
            assertThat(updated.getTitle()).isEqualTo("수정 제목");
            assertThat(updated.getContent()).isEqualTo("수정 내용");
            assertThat(updated.getImageUrl()).isEqualTo("https://s3.url/new.jpg");
            assertThat(updated.getExpirationDate()).isEqualTo(newExpirationDate);
        }

        @Test
        void 작성자가_아니면_SHARE_FORBIDDEN_예외가_발생한다() {
            saveUserAndLogin();
            ShareCreateResponse created = shareService.createShare(createRequest());
            User other = saveOtherUser();
            login(other);
            ShareUpdateRequest update =
                    new ShareUpdateRequest("수정 제목", "수정 내용", "https://s3.url/new.jpg", EXPIRATION_DATE);

            assertThatThrownBy(() -> shareService.updateShare(created.shareId(), update))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(SHARE_FORBIDDEN);
        }

        @Test
        void 존재하지_않는_shareId면_SHARE_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();
            ShareUpdateRequest update =
                    new ShareUpdateRequest("수정 제목", "수정 내용", "https://s3.url/new.jpg", EXPIRATION_DATE);

            assertThatThrownBy(() -> shareService.updateShare(9999L, update))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(SHARE_NOT_FOUND);
        }
    }

    @Nested
    class 나눔_게시글을_삭제할_때 {

        @Test
        void 작성자가_호출하면_게시글이_삭제된다() {
            saveUserAndLogin();
            ShareCreateResponse created = shareService.createShare(createRequest());

            shareService.deleteShare(created.shareId());

            assertThat(shareRepository.findById(created.shareId())).isEmpty();
        }

        @Test
        void 작성자가_아니면_SHARE_FORBIDDEN_예외가_발생한다() {
            saveUserAndLogin();
            ShareCreateResponse created = shareService.createShare(createRequest());
            User other = saveOtherUser();
            login(other);

            assertThatThrownBy(() -> shareService.deleteShare(created.shareId()))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(SHARE_FORBIDDEN);
        }

        @Test
        void 존재하지_않는_shareId면_SHARE_NOT_FOUND_예외가_발생한다() {
            saveUserAndLogin();

            assertThatThrownBy(() -> shareService.deleteShare(9999L))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(SHARE_NOT_FOUND);
        }
    }

    private ShareCreateRequest createRequest() {
        return new ShareCreateRequest(TITLE, CONTENT, IMAGE_URL, EXPIRATION_DATE);
    }

    private User saveUserAndLogin() {
        User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
        User saved = userRepository.save(user);
        login(saved);
        return saved;
    }

    private User saveOtherUser() {
        User user = User.signup(
                DORMITORY, OTHER_ROOM_NUMBER, OTHER_STUDENT_ID, OTHER_NAME, OTHER_NICKNAME, ENCODED_PASSWORD);
        return userRepository.save(user);
    }

    private void login(User user) {
        PrincipalDetails principal = PrincipalDetails.of(user.getId(), user.getRole(), user.getVerificationStatus());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
