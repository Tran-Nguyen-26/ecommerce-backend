package com.ttn.ecommerce.modules.user.api;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.infrastructure.security.AuthUtils;
import com.ttn.ecommerce.modules.user.application.UserService;
import com.ttn.ecommerce.modules.user.application.dto.request.ChangePasswordRequest;
import com.ttn.ecommerce.modules.user.application.dto.request.UpdateProfileRequest;
import com.ttn.ecommerce.modules.user.application.dto.response.UserDetailResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "Thông tin người dùng")
public class UserController {

  private final UserService userService;

  @Operation(summary = "Xem thông tin cá nhân")
  @GetMapping("/me")
  public ResponseEntity<ApiResponse<UserDetailResponse>> getMe(
        Authentication authentication) {
    UUID userId = AuthUtils.getCurrentUserId(authentication);
    return ResponseEntity.ok(ApiResponse.ok(userService.getMe(userId)));
  }

  @Operation(summary = "Cập nhật thông tin cá nhân")
  @PutMapping("/me")
  public ResponseEntity<ApiResponse<UserDetailResponse>> updateProfile(
          Authentication auth,
          @Valid @RequestBody UpdateProfileRequest request) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(
      ApiResponse.ok(
          userService.updateProfile(userId, request),"Cập nhật thông tin thành công"));
  }

  @Operation(summary = "Đỏi mật khẩu")
  @PutMapping("/me/password")
  public ResponseEntity<ApiResponse<Void>> changePassword(
          Authentication auth,
          @Valid @RequestBody ChangePasswordRequest request) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    userService.changePassword(userId, request);
    return ResponseEntity.ok(
      ApiResponse.ok("Đổi mật khẩu thành công. Vui lòng đăng nhập lại"));
    }
}