package com.smarthrms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessMinutes;

    public JwtService(
            @Value("${smarthrms.jwt.secret}") String secret,
            @Value("${smarthrms.jwt.access-minutes}") long accessMinutes
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMinutes = accessMinutes;
    }

    public String createAccessToken(CurrentUser user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.userId())
                .claim("companyId", user.companyId())
                .claim("roleId", user.roleId())
                .claim("roleName", user.roleName())
                .claim("name", user.name())
                .claim("email", user.email())
                .claim("superAdmin", user.superAdmin())
                .claim("permissions", List.copyOf(user.permissions()))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessMinutes * 60)))
                .signWith(key)
                .compact();
    }

    public CurrentUser parse(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        @SuppressWarnings("unchecked")
        List<String> permissions = claims.get("permissions", List.class);
        return new CurrentUser(
                claims.getSubject(),
                claims.get("companyId", String.class),
                claims.get("roleId", String.class),
                claims.get("roleName", String.class),
                claims.get("name", String.class),
                claims.get("email", String.class),
                Boolean.TRUE.equals(claims.get("superAdmin", Boolean.class)),
                permissions == null ? java.util.Set.of() : java.util.Set.copyOf(permissions)
        );
    }
}
