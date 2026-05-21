package com.hongik.benppang.global.auth;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.user.domain.Role;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.global.exception.CustomException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UserUtil {

    public static Long getCurrentUserId() {
        return getCurrent().getUserId();
    }

    public static Role getCurrentRole() {
        return getCurrent().getRole();
    }

    public static VerificationStatus getCurrentVerificationStatus() {
        return getCurrent().getVerificationStatus();
    }

    public static PrincipalDetails getCurrent() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof PrincipalDetails principal)) {
            throw CustomException.from(AUTH_UNAUTHENTICATED);
        }
        return principal;
    }
}
