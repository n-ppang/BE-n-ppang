package com.hongik.benppang.global.auth.jwt;

import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.domain.user.domain.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET = "unit-test-jwt-secret-with-enough-length-for-hmac-sha256!!";
    private static final long EXPIRATION_SECONDS = 3600L;

    private final JwtService jwtService = new JwtService(new JwtProperty(SECRET, EXPIRATION_SECONDS));

    @Nested
    class 액세스_토큰을_생성할_때 {

        @Test
        void subject에_userId가_담긴다() {
            Long userId = 1L;

            String token = jwtService.createAccessToken(userId, Role.ROLE_USER);

            Claims claims = parse(token).getPayload();
            assertThat(claims.getSubject()).isEqualTo(userId.toString());
        }

        @Test
        void role_claim이_그대로_담긴다() {
            String token = jwtService.createAccessToken(1L, Role.ROLE_USER);

            Claims claims = parse(token).getPayload();
            assertThat(claims.get("role", String.class)).isEqualTo("ROLE_USER");
        }

        @Test
        void 관리자_role도_그대로_담긴다() {
            String token = jwtService.createAccessToken(1L, Role.ROLE_ADMIN);

            Claims claims = parse(token).getPayload();
            assertThat(claims.get("role", String.class)).isEqualTo("ROLE_ADMIN");
        }

        @Test
        void 만료시각은_발급시각으로부터_설정된_시간_이후다() {
            String token = jwtService.createAccessToken(1L, Role.ROLE_USER);

            Claims claims = parse(token).getPayload();
            long diffSeconds =
                    (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / 1_000L;
            assertThat(diffSeconds).isEqualTo(EXPIRATION_SECONDS);
        }
    }

    private Jws<Claims> parse(String token) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
    }
}
