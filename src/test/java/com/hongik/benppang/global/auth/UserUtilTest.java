package com.hongik.benppang.global.auth;

import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.domain.user.domain.Role;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.global.exception.CustomException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class UserUtilTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    class Principal이_PrincipalDetails일_때 {

        @Test
        void getCurrentUserId는_userId를_반환한다() {
            Long userId = 42L;
            setAuthenticatedPrincipal(userId, Role.ROLE_USER, VerificationStatus.APPROVED);

            assertThat(UserUtil.getCurrentUserId()).isEqualTo(userId);
        }

        @Test
        void getCurrentRole은_role을_반환한다() {
            setAuthenticatedPrincipal(1L, Role.ROLE_ADMIN, VerificationStatus.APPROVED);

            assertThat(UserUtil.getCurrentRole()).isEqualTo(Role.ROLE_ADMIN);
        }

        @Test
        void getCurrentVerificationStatus는_verificationStatus를_반환한다() {
            setAuthenticatedPrincipal(1L, Role.ROLE_USER, VerificationStatus.PENDING);

            assertThat(UserUtil.getCurrentVerificationStatus()).isEqualTo(VerificationStatus.PENDING);
        }

        @Test
        void getCurrent는_PrincipalDetails를_반환한다() {
            setAuthenticatedPrincipal(7L, Role.ROLE_USER, VerificationStatus.APPROVED);

            PrincipalDetails current = UserUtil.getCurrent();

            assertThat(current.getUserId()).isEqualTo(7L);
            assertThat(current.getRole()).isEqualTo(Role.ROLE_USER);
            assertThat(current.getVerificationStatus()).isEqualTo(VerificationStatus.APPROVED);
        }
    }

    @Nested
    class 인증되지_않은_컨텍스트일_때 {

        @Test
        void Authentication이_null이면_AUTH_UNAUTHENTICATED_예외가_발생한다() {
            SecurityContextHolder.clearContext();

            assertThatThrownBy(UserUtil::getCurrentUserId)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_UNAUTHENTICATED);
        }

        @Test
        void Principal이_PrincipalDetails가_아니면_AUTH_UNAUTHENTICATED_예외가_발생한다() {
            SecurityContextHolder.getContext()
                    .setAuthentication(new AnonymousAuthenticationToken(
                            "key", "anonymousUser", java.util.List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));

            assertThatThrownBy(UserUtil::getCurrentUserId)
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_UNAUTHENTICATED);
        }
    }

    private void setAuthenticatedPrincipal(Long userId, Role role, VerificationStatus status) {
        PrincipalDetails principal = PrincipalDetails.of(userId, role, status);
        SecurityContextHolder.getContext()
                .setAuthentication(
                        new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }
}
