package com.ttn.ecommerce.modules.user.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.infrastructure.security.AuthUtils;
import com.ttn.ecommerce.modules.user.application.AddressService;
import com.ttn.ecommerce.modules.user.application.dto.request.AddressRequest;
import com.ttn.ecommerce.modules.user.application.dto.response.AddressResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users/me/addresses")
@RequiredArgsConstructor
@Tag(name = "Address", description = "Quản lí địa chỉ")
public class AddressController {

  private final AddressService addressService;

  @Operation(summary = "Lấy danh sách tất cả địa chỉ")
  @GetMapping
  public ResponseEntity<ApiResponse<List<AddressResponse>>> getAll(
          Authentication auth) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(
      ApiResponse.ok(addressService.getAddresses(userId)));
  }

  @Operation(summary = "Thêm địa chỉ mới")
  @PostMapping
  public ResponseEntity<ApiResponse<AddressResponse>> create(
          Authentication auth,
          @Valid @RequestBody AddressRequest request) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(
          addressService.createAddress(userId, request),
          "Thêm địa chỉ thành công"));
  }

  @Operation(summary = "Cập nhật địa chỉ")
  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<AddressResponse>> update(
          Authentication auth,
          @PathVariable UUID id,
          @Valid @RequestBody AddressRequest request) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(
      ApiResponse.ok(
        addressService.updateAddress(userId, id, request)));
  }

  @Operation(summary = "Xóa địa chỉ")
  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Void>> delete(
          Authentication auth,
          @PathVariable UUID id) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    addressService.deleteAddress(userId, id);
    return ResponseEntity.ok(
      ApiResponse.ok("Xóa địa chỉ thành công"));
  }

  @Operation(summary = "Đặt làm địa chỉ mặc định")
  @PutMapping("/{id}/default")
  public ResponseEntity<ApiResponse<AddressResponse>> setDefault(
          Authentication auth,
          @PathVariable UUID id) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(
      ApiResponse.ok(
        addressService.setDefault(userId, id),
        "Đặt địa chỉ mặc định thành công"));
  }
}