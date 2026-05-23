package com.hongik.benppang.global.auth.util;

import static com.hongik.benppang.config.constant.TestUserConstant.*;
import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.Role;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class UserUtilTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserUtil userUtil = new UserUtil(userRepository);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    class Principal이_PrincipalDetails일_때 {

        @Test
        void getCurrent는_조회된_User를_반환한다() {
            User user = User.signup(DORMITORY, ROOM_NUMBER, STUDENT_ID, NAME, NICKNAME, ENCODED_PASSWORD);
            when(userRepository.findById(7L)).thenReturn(Optional.of(user));
            setAuthenticatedPrincipal(7L, Role.ROLE_USER, VerificationStatus.APPROVED);

            User current = userUtil.getCurrentUser();

            assertThat(current).isSameAs(user);
        }

        @Test
        void 조회된_사용자가_없으면_AUTH_UNAUTHENTICATED_예외가_발생한다() {
            when(userRepository.findById(7L)).thenReturn(Optional.empty());
            setAuthenticatedPrincipal(7L, Role.ROLE_USER, VerificationStatus.APPROVED);

            assertThatThrownBy(userUtil::getCurrentUser)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_UNAUTHENTICATED);
        }
    }

    @Nested
    class 인증되지_않은_컨텍스트일_때 {

        @Test
        void Authentication이_null이면_AUTH_UNAUTHENTICATED_예외가_발생한다() {
            SecurityContextHolder.clearContext();

            assertThatThrownBy(userUtil::getCurrentUser)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_UNAUTHENTICATED);
        }

        @Test
        void Principal이_PrincipalDetails가_아니면_ClassCastException이_발생한다() {
            SecurityContextHolder.getContext()
                    .setAuthentication(new AnonymousAuthenticationToken(
                            "key", "anonymousUser", java.util.List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));

            assertThatThrownBy(userUtil::getCurrentUser).isInstanceOf(ClassCastException.class);
        }
    }

    private void setAuthenticatedPrincipal(Long userId, Role role, VerificationStatus status) {
        PrincipalDetails principal = PrincipalDetails.of(userId, role, status);
        SecurityContextHolder.getContext()
                .setAuthentication(
                        new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }
}
