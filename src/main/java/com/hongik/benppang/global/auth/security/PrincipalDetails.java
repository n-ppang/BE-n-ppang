package com.hongik.benppang.global.auth.security;

import com.hongik.benppang.domain.user.domain.Role;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import java.util.Collection;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
@RequiredArgsConstructor
public class PrincipalDetails implements UserDetails {

    private final Long userId;
    private final Role role;
    private final VerificationStatus verificationStatus;

    public static PrincipalDetails of(Long userId, Role role, VerificationStatus verificationStatus) {
        return new PrincipalDetails(userId, role, verificationStatus);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()), new SimpleGrantedAuthority(verificationStatus.name()));
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return String.valueOf(userId);
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
