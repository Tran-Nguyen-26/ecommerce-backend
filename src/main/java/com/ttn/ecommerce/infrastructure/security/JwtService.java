package com.ttn.ecommerce.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ttn.ecommerce.modules.user.domain.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

  @Value("${app.jwt.secret}")
  private String secret;

  @Value("${app.jwt.access-expiration}")
  private long accessExpiration;    // seconds

  @Value("${app.jwt.refresh-expiration}")
  private long refreshExpiration;   // seconds

  private SecretKey getSigningKey() {
      return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String generateAccessToken(User user) {
    return Jwts.builder()
      .subject(user.getId().toString())
      .claim("email", user.getEmail())
      .claim("role", user.getRole().name())
      .issuedAt(new Date())
      .expiration(new Date(System.currentTimeMillis() + accessExpiration * 1000))
      .signWith(getSigningKey())
      .compact();
  }

  public String generateRefreshToken() {
    return UUID.randomUUID().toString()
      + UUID.randomUUID().toString().replace("-", "");
  }

  public Claims parseToken(String token) {
    return Jwts.parser()
      .verifyWith(getSigningKey())
      .build()
      .parseSignedClaims(token)
      .getPayload();
  }

  public UUID extractUserId(String token) {
    return UUID.fromString(parseToken(token).getSubject());
  }

  public boolean isTokenValid(String token) {
    try {
      parseToken(token);
      return true;
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }
}