package com.hongik.benppang.global.auth;

import com.hongik.benppang.domain.user.domain.Role;
import com.hongik.benppang.domain.user.domain.VerificationStatus;

public record JwtClaims(Long userId, Role role, VerificationStatus verificationStatus) {}
