package com.hongik.benppang.global.auth.jwt;

import com.hongik.benppang.domain.user.domain.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

@Service
@EnableConfigurationProperties(JwtProperty.class)
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationSeconds;

    public JwtService(JwtProperty jwtProperty) {
        this.signingKey = Keys.hmacShaKeyFor(jwtProperty.getSecret().getBytes(StandardCharsets.UTF_8));
        this.expirationSeconds = jwtProperty.getExpirationSeconds();
    }

    public String createAccessToken(Long userId, Role role) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + expirationSeconds * 1_000L);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", role.name())
                .issuedAt(now)
                .expiration(expiresAt)
                .signWith(signingKey)
                .compact();
    }
}
