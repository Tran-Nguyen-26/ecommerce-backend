package com.ttn.ecommerce.modules.user.application;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.ttn.ecommerce.infrastructure.email.EmailService;
import com.ttn.ecommerce.infrastructure.security.JwtService;
import com.ttn.ecommerce.modules.user.application.dto.response.AuthResponse;
import com.ttn.ecommerce.modules.user.application.dto.response.UserDetailResponse;
import com.ttn.ecommerce.modules.user.application.dto.request.AdminUpdateUserStatusRequest;
import com.ttn.ecommerce.modules.user.application.dto.request.ChangePasswordRequest;
import com.ttn.ecommerce.modules.user.application.dto.request.ForgotPasswordRequest;
import com.ttn.ecommerce.modules.user.application.dto.request.LoginRequest;
import com.ttn.ecommerce.modules.user.application.dto.request.RegisterRequest;
import com.ttn.ecommerce.modules.user.application.dto.request.ResetPasswordRequest;
import com.ttn.ecommerce.modules.user.application.dto.request.UpdateProfileRequest;
import com.ttn.ecommerce.modules.user.domain.RefreshToken;
import com.ttn.ecommerce.modules.user.domain.User;
import com.ttn.ecommerce.modules.user.infrastructure.RefreshTokenJpaRepository;
import com.ttn.ecommerce.modules.user.infrastructure.UserJpaRepository;
import com.ttn.ecommerce.shared.cache.CachePort;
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
  private final EmailService emailService;
  private final CachePort cachePort;

  @Value("${app.jwt.refresh-expiration}")
  private long refreshExpiration;

  // ── Register ──────────────────────────────────────────
  public UserDetailResponse register(RegisterRequest request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
    }

    User user = new User();
    user.setEmail(request.email());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setFullName(request.fullName());
    user.setPhone(request.phone());

    return UserDetailResponse.from(userRepository.save(user));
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

  // ── Change Password ───────────────────────────────────
  public void changePassword(UUID userId, ChangePasswordRequest request) {
    // Kiểm tra confirmPassword khớp
    if (!request.newPassword().equals(request.confirmPassword())) {
      throw new BusinessException(ErrorCode.PASSWORD_NOT_MATCH);
    }

    User user = userRepository.findById(userId)
      .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

    // Kiểm tra mật khẩu hiện tại đúng không
    if (!passwordEncoder.matches(
            request.currentPassword(), user.getPasswordHash())) {
        throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
    }

    // Không cho đặt lại mật khẩu cũ
    if (passwordEncoder.matches(
            request.newPassword(), user.getPasswordHash())) {
      throw new BusinessException(ErrorCode.SAME_PASSWORD);
    }

    user.setPasswordHash(
        passwordEncoder.encode(request.newPassword()));
    userRepository.save(user);

    // Revoke tất cả refresh token → buộc đăng nhập lại
    refreshTokenRepository.deleteAllByUserId(userId);
  }


  // ── Forgot Password ───────────────────────────────────
  public void forgotPassword(ForgotPasswordRequest request) {
    // Không báo email không tồn tại → tránh email enumeration
    userRepository.findByEmail(request.email())
      .ifPresent(user -> {
        String token = UUID.randomUUID().toString();

        // Lưu Redis TTL 15 phút
        cachePort.put(
            "reset:" + token,
            user.getId().toString(),
            Duration.ofMinutes(15)
        );

        emailService.sendResetPassword(
            user.getEmail(),
            user.getFullName(),
            token
        );
      });
  }

  // ── Reset Password ────────────────────────────────────
  public void resetPassword(ResetPasswordRequest request) {
      if (!request.newPassword().equals(request.confirmPassword())) {
          throw new BusinessException(ErrorCode.PASSWORD_NOT_MATCH);
      }

      // Tìm userId từ Redis
      Optional<String> userIdStr = cachePort.get(
          "reset:" + request.token(),
          new TypeReference<String>() {}
      );

      UUID userId = userIdStr
          .map(UUID::fromString)
          .orElseThrow(() -> new BusinessException(
              ErrorCode.RESET_TOKEN_INVALID));

      User user = userRepository.findById(userId)
          .orElseThrow(() -> new BusinessException(
              ErrorCode.USER_NOT_FOUND));

      // Không cho đặt lại mật khẩu cũ
      if (passwordEncoder.matches(
              request.newPassword(), user.getPasswordHash())) {
          throw new BusinessException(ErrorCode.SAME_PASSWORD);
      }

      user.setPasswordHash(
          passwordEncoder.encode(request.newPassword()));
      userRepository.save(user);

      // Xóa token — chỉ dùng 1 lần
      cachePort.evict("reset:" + request.token());

      // Revoke tất cả refresh token → buộc đăng nhập lại
      refreshTokenRepository.deleteAllByUserId(userId);
  }

  // ── Get current user ──────────────────────────────────
  @Transactional(readOnly = true)
  public UserDetailResponse getMe(UUID userId) {
    User user = userRepository.findById(userId)
      .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    return UserDetailResponse.from(user);
  }

  // ── Update Profile ────────────────────────────────────
  public UserDetailResponse updateProfile(UUID userId, UpdateProfileRequest request) {
    User user = userRepository.findById(userId)
      .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

    user.setFullName(request.fullName());
    user.setPhone(request.phone());

    return UserDetailResponse.from(userRepository.save(user));
  }

  // ── Admin: Get All Users ──────────────────────────────
  @Transactional(readOnly = true)
  public Page<UserDetailResponse> getAllUsers(String search, Pageable pageable) {
    if (search != null && !search.isBlank()) {
      return userRepository
        .findAllByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
          search, search, pageable)
        .map(UserDetailResponse::from);
    }
    return userRepository.findAll(pageable)
      .map(UserDetailResponse::from);
  }

  // ── Admin: Update User Status ─────────────────────────
  public UserDetailResponse updateUserStatus(UUID userId,
          AdminUpdateUserStatusRequest request) {
    User user = userRepository.findById(userId)
      .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

    // Không cho ban chính mình
    user.setStatus(request.status());

    // Nếu ban → revoke tất cả token
    if (request.status() == User.UserStatus.BANNED) {
      refreshTokenRepository.deleteAllByUserId(userId);
    }

    return UserDetailResponse.from(userRepository.save(user));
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

    return AuthResponse.of(accessToken, refreshTokenStr, refreshExpiration);
  }
}