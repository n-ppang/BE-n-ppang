package com.hongik.benppang.global.auth;

import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.domain.user.domain.Role;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.global.auth.security.PrincipalDetails;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

class PrincipalDetailsTest {

    @Test
    void getAuthorities는_role과_verificationStatus를_각각_권한으로_반환한다() {
        Long userId = 1L;

        PrincipalDetails principal = PrincipalDetails.of(userId, Role.ROLE_USER, VerificationStatus.APPROVED);

        assertThat(principal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_USER", "APPROVED");
    }

    @Test
    void 관리자와_PENDING_조합도_두_권한을_반환한다() {
        PrincipalDetails principal = PrincipalDetails.of(2L, Role.ROLE_ADMIN, VerificationStatus.PENDING);

        assertThat(principal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_ADMIN", "PENDING");
    }

    @Test
    void getUserId_getRole_getVerificationStatus는_생성시_전달된_값을_반환한다() {
        Long userId = 42L;
        Role role = Role.ROLE_USER;
        VerificationStatus status = VerificationStatus.REJECTED;

        PrincipalDetails principal = PrincipalDetails.of(userId, role, status);

        assertThat(principal.getUserId()).isEqualTo(userId);
        assertThat(principal.getRole()).isEqualTo(role);
        assertThat(principal.getVerificationStatus()).isEqualTo(status);
    }

    @Test
    void getUsername은_userId_문자열을_반환한다() {
        PrincipalDetails principal = PrincipalDetails.of(7L, Role.ROLE_USER, VerificationStatus.APPROVED);

        assertThat(principal.getUsername()).isEqualTo("7");
    }

    @Test
    void getPassword는_null을_반환한다() {
        PrincipalDetails principal = PrincipalDetails.of(1L, Role.ROLE_USER, VerificationStatus.APPROVED);

        assertThat(principal.getPassword()).isNull();
    }

    @Test
    void 계정상태_플래그는_모두_true를_반환한다() {
        PrincipalDetails principal = PrincipalDetails.of(1L, Role.ROLE_USER, VerificationStatus.PENDING);

        assertThat(principal.isAccountNonExpired()).isTrue();
        assertThat(principal.isAccountNonLocked()).isTrue();
        assertThat(principal.isCredentialsNonExpired()).isTrue();
        assertThat(principal.isEnabled()).isTrue();
    }
}
