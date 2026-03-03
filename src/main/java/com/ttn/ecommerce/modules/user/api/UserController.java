package com.ttn.ecommerce.modules.user.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.user.application.UserService;
import com.ttn.ecommerce.modules.user.application.dto.UserResponse;
import com.ttn.ecommerce.modules.user.domain.User;
import com.ttn.ecommerce.shared.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;

  @GetMapping("/me")
  public ResponseEntity<ApiResponse<UserResponse>> getMe(
        Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(ApiResponse.ok(userService.getMe(user.getId())));
  }
}