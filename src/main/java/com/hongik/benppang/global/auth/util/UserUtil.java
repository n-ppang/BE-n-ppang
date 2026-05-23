package com.hongik.benppang.global.auth.util;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.user.dao.UserRepository;
import com.hongik.benppang.domain.user.domain.User;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public final class UserUtil {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw CustomException.from(AUTH_UNAUTHENTICATED);
        }

        PrincipalDetails principal = (PrincipalDetails) authentication.getPrincipal();
        return userRepository
                .findById(principal.getUserId())
                .orElseThrow(() -> CustomException.from(AUTH_UNAUTHENTICATED));
    }
}
