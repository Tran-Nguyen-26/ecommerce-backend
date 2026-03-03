package com.ttn.ecommerce.modules.payment.api;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.payment.application.PaymentService;
import com.ttn.ecommerce.shared.exception.BusinessException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
public class VNPayCallbackController {

  private final PaymentService paymentService;

  // Public endpoint — VNPay gọi về đây
  @GetMapping("/callback/vnpay")
  public ResponseEntity<String> callback(
          @RequestParam Map<String, String> params) {
    log.info("VNPay callback: txnRef={}  responseCode={}",
      params.get("vnp_TxnRef"),
      params.get("vnp_ResponseCode"));
    try {
      paymentService.handleVNPayCallback(params);
      return ResponseEntity.ok("OK");
    } catch (BusinessException e) {
      log.error("VNPay callback error: {}", e.getMessage());
      return ResponseEntity.badRequest().body("FAILED");
    }
  }
}