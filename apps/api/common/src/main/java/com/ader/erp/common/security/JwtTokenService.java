package com.ader.erp.common.security;

import com.ader.erp.common.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {

  private final JwtProperties jwtProperties;

  public JwtTokenService(JwtProperties jwtProperties) {
    this.jwtProperties = jwtProperties;
  }

  public String generateToken(AppPrincipal principal, Instant issuedAt, Instant expiresAt) {
    return Jwts.builder()
        .subject(principal.username())
        .issuer(jwtProperties.issuer())
        .issuedAt(Date.from(issuedAt))
        .expiration(Date.from(expiresAt))
        .claim("uid", principal.userId())
        .claim("orgId", principal.orgId())
        .claim("orgCode", principal.orgCode())
        .claim("sid", principal.sessionId())
        .claim("displayName", principal.displayName())
        .signWith(resolveSigningKey())
        .compact();
  }

  public JwtClaims parse(String token) {
    Claims claims = Jwts.parser()
        .verifyWith(resolveSigningKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();

    return new JwtClaims(
        claims.get("uid", Long.class),
        claims.get("orgId", Long.class),
        claims.get("orgCode", String.class),
        claims.getSubject(),
        claims.get("displayName", String.class),
        claims.get("sid", String.class)
    );
  }

  private SecretKey resolveSigningKey() {
    byte[] secretBytes = jwtProperties.secret().length() >= 32
        ? jwtProperties.secret().getBytes(StandardCharsets.UTF_8)
        : Decoders.BASE64.decode(jwtProperties.secret());
    return Keys.hmacShaKeyFor(secretBytes);
  }

  public record JwtClaims(
      Long userId,
      Long orgId,
      String orgCode,
      String username,
      String displayName,
      String sessionId
  ) {
  }
}
