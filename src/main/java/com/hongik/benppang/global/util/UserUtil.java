package com.hongik.benppang.global.util;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.global.auth.security.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public final class UserUtil {

    public PrincipalDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof PrincipalDetails principal)) {
            throw CustomException.from(AUTH_UNAUTHENTICATED);
        }
        return principal;
    }
}
