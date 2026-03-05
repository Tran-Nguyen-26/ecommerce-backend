package com.ttn.ecommerce.modules.order.api;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.order.application.VoucherService;
import com.ttn.ecommerce.modules.order.application.dto.request.VoucherRequest;
import com.ttn.ecommerce.modules.order.application.dto.response.VoucherResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/vouchers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminVoucherController {

  private final VoucherService voucherService;

  @GetMapping
  public ResponseEntity<ApiResponse<Page<VoucherResponse>>> getAll(
          @RequestParam(defaultValue = "0")  int page,
          @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(ApiResponse.ok(
      voucherService.getAll(PageRequest.of(page, size))));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<VoucherResponse>> create(
          @Valid @RequestBody VoucherRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(
        voucherService.create(request),"Tạo voucher thành công"));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<VoucherResponse>> update(
          @PathVariable UUID id,
          @Valid @RequestBody VoucherRequest request) {
    return ResponseEntity.ok(ApiResponse.ok(voucherService.update(id, request)));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Void>> delete(
          @PathVariable UUID id) {
    voucherService.delete(id);
    return ResponseEntity.ok(ApiResponse.ok("Xóa voucher thành công"));
  }
}