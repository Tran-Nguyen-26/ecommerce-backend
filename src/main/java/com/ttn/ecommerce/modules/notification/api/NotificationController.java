package com.ttn.ecommerce.modules.notification.api;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.ttn.ecommerce.infrastructure.security.AuthUtils;
import com.ttn.ecommerce.modules.notification.application.SseEmitterManager;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notifications", description = "Thông báo")
public class NotificationController {

  private final SseEmitterManager emitterManager;

  @Operation(summary = "Đăng ký nhận thông báo realtime")
  @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter subscribe(Authentication auth) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return emitterManager.subscribe(userId);
  }

  // Admin — xem số connection đang active
  @Operation(summary = "Admin xem số kết nối đang hoạt động")
  @GetMapping("/admin/connections")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<Map<String, Integer>>> getConnections() {
    return ResponseEntity.ok(ApiResponse.ok(
        Map.of("active", emitterManager.getActiveConnections())));
  }
}