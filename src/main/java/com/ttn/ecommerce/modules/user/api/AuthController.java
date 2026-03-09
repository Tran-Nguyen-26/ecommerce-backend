package com.ttn.ecommerce.modules.user.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.user.application.UserService;
import com.ttn.ecommerce.modules.user.application.dto.response.AuthResponse;
import com.ttn.ecommerce.modules.user.application.dto.response.UserDetailResponse;
import com.ttn.ecommerce.modules.user.application.dto.request.LoginRequest;
import com.ttn.ecommerce.modules.user.application.dto.request.RegisterRequest;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Đăng ký, đăng nhập, đăng xuất, refresh token")
public class AuthController {

  private final UserService userService;

  @Operation(summary = "Đăng ký tài khoản")
  @PostMapping("/register")
  public ResponseEntity<ApiResponse<UserDetailResponse>> register(
          @Valid @RequestBody RegisterRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(userService.register(request), "Đăng ký thành công"));
  }

  @Operation(summary = "Đăng nhập")
  @PostMapping("/login")
  public ResponseEntity<ApiResponse<AuthResponse>> login(
          @Valid @RequestBody LoginRequest request) {
    return ResponseEntity.ok(ApiResponse.ok(userService.login(request)));
  }

  @Operation(summary = "Refresh token")
  @PostMapping("/refresh-token")
  public ResponseEntity<ApiResponse<AuthResponse>> refresh(
          @RequestBody Map<String, String> body) {
    String refreshToken = body.get("refreshToken");
    return ResponseEntity.ok(
      ApiResponse.ok(userService.refreshToken(refreshToken)));
  }

  @Operation(summary = "Đăng xuất")
  @PostMapping("/logout")
  public ResponseEntity<ApiResponse<Void>> logout(
          @RequestBody Map<String, String> body) {
    userService.logout(body.get("refreshToken"));
    return ResponseEntity.ok(ApiResponse.ok("Đăng xuất thành công"));
  }
}