package com.ttn.ecommerce.modules.user.api;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.user.domain.User;
import com.ttn.ecommerce.modules.user.application.UserService;
import com.ttn.ecommerce.modules.user.application.dto.request.AdminUpdateUserStatusRequest;
import com.ttn.ecommerce.modules.user.application.dto.response.UserDetailResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

  private final UserService userService;

  @GetMapping
  public ResponseEntity<ApiResponse<Page<UserDetailResponse>>> getAll(
          @RequestParam(required = false) String search,
          @RequestParam(defaultValue = "0")  int page,
          @RequestParam(defaultValue = "20") int size,
          @RequestParam(defaultValue = "createdAt,desc") String sort) {

    String[] sortParts = sort.split(",");
    Sort.Direction dir = sortParts.length > 1
      && sortParts[1].equalsIgnoreCase("asc")
      ? Sort.Direction.ASC : Sort.Direction.DESC;

    Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortParts[0]));

    return ResponseEntity.ok(
      ApiResponse.ok(userService.getAllUsers(search, pageable)));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<UserDetailResponse>> getUser(
          @PathVariable UUID id) {
    return ResponseEntity.ok(ApiResponse.ok(userService.getMe(id)));
  }

  @PutMapping("/{id}/status")
  public ResponseEntity<ApiResponse<UserDetailResponse>> updateStatus(
          @PathVariable UUID id,
          @Valid @RequestBody AdminUpdateUserStatusRequest request) {
    return ResponseEntity.ok(
      ApiResponse.ok(
        userService.updateUserStatus(id, request),
        request.status() == User.UserStatus.BANNED
            ? "Đã khóa tài khoản"
            : "Đã mở khóa tài khoản"));
  }
}