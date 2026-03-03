package com.ttn.ecommerce.modules.user.application;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.infrastructure.security.JwtService;
import com.ttn.ecommerce.modules.user.application.dto.AuthResponse;
import com.ttn.ecommerce.modules.user.application.dto.LoginRequest;
import com.ttn.ecommerce.modules.user.application.dto.RegisterRequest;
import com.ttn.ecommerce.modules.user.application.dto.UserResponse;
import com.ttn.ecommerce.modules.user.domain.RefreshToken;
import com.ttn.ecommerce.modules.user.domain.User;
import com.ttn.ecommerce.modules.user.infrastructure.RefreshTokenJpaRepository;
import com.ttn.ecommerce.modules.user.infrastructure.UserJpaRepository;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

  private final UserJpaRepository     userRepository;
  private final RefreshTokenJpaRepository refreshTokenRepository;
  private final PasswordEncoder       passwordEncoder;
  private final JwtService            jwtService;

  @Value("${app.jwt.refresh-expiration}")
  private long refreshExpiration;

  // ── Register ──────────────────────────────────────────
  public UserResponse register(RegisterRequest request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
    }

    User user = new User();
    user.setEmail(request.email());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setFullName(request.fullName());
    user.setPhone(request.phone());

    return UserResponse.from(userRepository.save(user));
  }

  // ── Login ─────────────────────────────────────────────
  public AuthResponse login(LoginRequest request) {
    User user = userRepository.findByEmail(request.email())
      .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
    }

    if (user.getStatus() == User.UserStatus.BANNED) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    return generateTokenPair(user);
  }

  // ── Refresh Token ─────────────────────────────────────
  public AuthResponse refreshToken(String refreshTokenStr) {
    RefreshToken refreshToken = refreshTokenRepository
      .findByToken(refreshTokenStr)
      .orElseThrow(() -> new BusinessException(ErrorCode.TOKEN_INVALID));

    if (refreshToken.isRevoked() ||
      refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
      throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
    }

    User user = userRepository.findById(refreshToken.getUserId())
      .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

    // Revoke token cũ
    refreshToken.setRevoked(true);
    refreshTokenRepository.save(refreshToken);

    return generateTokenPair(user);
  }

  // ── Logout ────────────────────────────────────────────
  public void logout(String refreshTokenStr) {
    refreshTokenRepository.findByToken(refreshTokenStr)
      .ifPresent(token -> {
        token.setRevoked(true);
        refreshTokenRepository.save(token);
      });
  }

  // ── Get current user ──────────────────────────────────
  @Transactional(readOnly = true)
  public UserResponse getMe(UUID userId) {
    User user = userRepository.findById(userId)
      .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    return UserResponse.from(user);
  }

  // ── Helper ────────────────────────────────────────────
  private AuthResponse generateTokenPair(User user) {
    String accessToken  = jwtService.generateAccessToken(user);
    String refreshTokenStr = jwtService.generateRefreshToken();

    RefreshToken refreshToken = new RefreshToken();
    refreshToken.setUserId(user.getId());
    refreshToken.setToken(refreshTokenStr);
    refreshToken.setExpiresAt(
      LocalDateTime.now().plusSeconds(refreshExpiration));
    refreshTokenRepository.save(refreshToken);

    return AuthResponse.of(accessToken, refreshTokenStr,
                            refreshExpiration);
  }
}