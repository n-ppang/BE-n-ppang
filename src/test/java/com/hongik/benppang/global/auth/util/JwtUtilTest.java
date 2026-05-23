package com.hongik.benppang.global.auth.util;

import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.user.domain.Role;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.global.auth.config.JwtProperty;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.exception.CustomException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class JwtUtilTest extends BaseIntegrationTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private JwtProperty jwtProperty;

    @Nested
    class 액세스_토큰을_생성할_때 {

        @Test
        void subject에_userId가_담긴다() {
            Long userId = 1L;

            String token = jwtUtil.createAccessToken(userId, Role.ROLE_USER, VerificationStatus.PENDING);

            Claims claims = parse(token).getPayload();
            assertThat(claims.getSubject()).isEqualTo(userId.toString());
        }

        @Test
        void role_claim이_그대로_담긴다() {
            String token = jwtUtil.createAccessToken(1L, Role.ROLE_USER, VerificationStatus.PENDING);

            Claims claims = parse(token).getPayload();
            assertThat(claims.get("role", String.class)).isEqualTo("ROLE_USER");
        }

        @Test
        void 관리자_role도_그대로_담긴다() {
            String token = jwtUtil.createAccessToken(1L, Role.ROLE_ADMIN, VerificationStatus.PENDING);

            Claims claims = parse(token).getPayload();
            assertThat(claims.get("role", String.class)).isEqualTo("ROLE_ADMIN");
        }

        @Test
        void verificationStatus_claim이_그대로_담긴다() {
            String token = jwtUtil.createAccessToken(1L, Role.ROLE_USER, VerificationStatus.APPROVED);

            Claims claims = parse(token).getPayload();
            assertThat(claims.get("verificationStatus", String.class)).isEqualTo("APPROVED");
        }

        @Test
        void 만료시각은_발급시각으로부터_설정된_시간_이후다() {
            String token = jwtUtil.createAccessToken(1L, Role.ROLE_USER, VerificationStatus.PENDING);

            Claims claims = parse(token).getPayload();
            long diffSeconds =
                    (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / 1_000L;
            assertThat(diffSeconds).isEqualTo(jwtProperty.getExpirationSeconds());
        }
    }

    @Nested
    class 토큰을_파싱할_때 {

        @Test
        void 정상_토큰이면_userId와_role과_verificationStatus가_담긴_PrincipalDetails를_반환한다() {
            Long userId = 7L;
            String token = jwtUtil.createAccessToken(userId, Role.ROLE_ADMIN, VerificationStatus.APPROVED);

            PrincipalDetails principal = jwtUtil.parse(token);

            assertThat(principal.getUserId()).isEqualTo(userId);
            assertThat(principal.getRole()).isEqualTo(Role.ROLE_ADMIN);
            assertThat(principal.getVerificationStatus()).isEqualTo(VerificationStatus.APPROVED);
        }

        @Test
        void 만료된_토큰이면_AUTH_INVALID_TOKEN_예외가_발생한다() {
            String expiredToken = buildExpiredToken();

            assertThatThrownBy(() -> jwtUtil.parse(expiredToken))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_TOKEN);
        }

        @Test
        void 시그니처가_다른_토큰이면_AUTH_INVALID_TOKEN_예외가_발생한다() {
            String foreignKeyToken = buildTokenWithForeignKey();

            assertThatThrownBy(() -> jwtUtil.parse(foreignKeyToken))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_TOKEN);
        }

        @Test
        void 형식이_잘못된_토큰이면_AUTH_INVALID_TOKEN_예외가_발생한다() {
            String malformed = "not.a.valid.jwt";

            assertThatThrownBy(() -> jwtUtil.parse(malformed))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_TOKEN);
        }

        @Test
        void 빈_문자열이면_AUTH_INVALID_TOKEN_예외가_발생한다() {
            assertThatThrownBy(() -> jwtUtil.parse(""))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_TOKEN);
        }

        @Test
        void role_claim이_없는_토큰이면_AUTH_INVALID_TOKEN_예외가_발생한다() {
            String token = buildTokenWithoutClaim("role");

            assertThatThrownBy(() -> jwtUtil.parse(token))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_TOKEN);
        }

        @Test
        void verificationStatus_claim이_없는_토큰이면_AUTH_INVALID_TOKEN_예외가_발생한다() {
            String token = buildTokenWithoutClaim("verificationStatus");

            assertThatThrownBy(() -> jwtUtil.parse(token))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_TOKEN);
        }
    }

    private Jws<Claims> parse(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtProperty.getSecret().getBytes(StandardCharsets.UTF_8));
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
    }

    private String buildExpiredToken() {
        SecretKey key = Keys.hmacShaKeyFor(jwtProperty.getSecret().getBytes(StandardCharsets.UTF_8));
        Date past = new Date(System.currentTimeMillis() - 10_000L);
        return Jwts.builder()
                .subject("1")
                .claim("role", Role.ROLE_USER.name())
                .claim("verificationStatus", VerificationStatus.PENDING.name())
                .issuedAt(new Date(past.getTime() - 1_000L))
                .expiration(past)
                .signWith(key)
                .compact();
    }

    private String buildTokenWithoutClaim(String claimToOmit) {
        SecretKey key = Keys.hmacShaKeyFor(jwtProperty.getSecret().getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        var builder = Jwts.builder().subject("1").issuedAt(now).expiration(new Date(now.getTime() + 60_000L));
        if (!"role".equals(claimToOmit)) {
            builder.claim("role", Role.ROLE_USER.name());
        }
        if (!"verificationStatus".equals(claimToOmit)) {
            builder.claim("verificationStatus", VerificationStatus.PENDING.name());
        }
        return builder.signWith(key).compact();
    }

    private String buildTokenWithForeignKey() {
        SecretKey foreignKey =
                Keys.hmacShaKeyFor("this-is-a-different-secret-key-that-is-32bytes!!".getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        return Jwts.builder()
                .subject("1")
                .claim("role", Role.ROLE_USER.name())
                .claim("verificationStatus", VerificationStatus.PENDING.name())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + 60_000L))
                .signWith(foreignKey)
                .compact();
    }
}
