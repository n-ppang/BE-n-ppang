package com.hongik.benppang.global.auth.util;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.domain.user.domain.Role;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.global.auth.config.JwtProperty;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtUtil {

    private final SecretKey signingKey;
    private final long expirationSeconds;

    public JwtUtil(JwtProperty jwtProperty) {
        this.signingKey = Keys.hmacShaKeyFor(jwtProperty.getSecret().getBytes(StandardCharsets.UTF_8));
        this.expirationSeconds = jwtProperty.getExpirationSeconds();
    }

    public String createAccessToken(Long userId, Role role, VerificationStatus verificationStatus) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + expirationSeconds * 1_000L);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", role.name())
                .claim("verificationStatus", verificationStatus.name())
                .issuedAt(now)
                .expiration(expiresAt)
                .signWith(signingKey)
                .compact();
    }

    public PrincipalDetails parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String subject = claims.getSubject();
            String roleClaim = claims.get("role", String.class);
            String verificationStatusClaim = claims.get("verificationStatus", String.class);
            if (subject == null || roleClaim == null || verificationStatusClaim == null) {
                throw CustomException.from(AUTH_INVALID_TOKEN);
            }

            Long userId = Long.parseLong(subject);
            Role role = Role.valueOf(roleClaim);
            VerificationStatus verificationStatus = VerificationStatus.valueOf(verificationStatusClaim);
            return PrincipalDetails.of(userId, role, verificationStatus);
        } catch (ExpiredJwtException
                | SecurityException
                | MalformedJwtException
                | UnsupportedJwtException
                | IllegalArgumentException e) {
            throw CustomException.from(AUTH_INVALID_TOKEN);
        }
    }
}
