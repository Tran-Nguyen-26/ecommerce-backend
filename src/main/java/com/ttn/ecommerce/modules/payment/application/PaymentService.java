package com.ttn.ecommerce.modules.payment.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.payment.application.dto.InitiatePaymentRequest;
import com.ttn.ecommerce.modules.payment.application.dto.PaymentResponse;
import com.ttn.ecommerce.modules.payment.application.port.OrderPort;
import com.ttn.ecommerce.modules.payment.domain.Payment;
import com.ttn.ecommerce.modules.payment.domain.PaymentEvent;
import com.ttn.ecommerce.modules.payment.infrastructure.PaymentEventJpaRepository;
import com.ttn.ecommerce.modules.payment.infrastructure.PaymentJpaRepository;
import com.ttn.ecommerce.modules.payment.infrastructure.vnpay.VNPayService;
import com.ttn.ecommerce.shared.event.EventItemInfo;
import com.ttn.ecommerce.shared.event.EventPublisherPort;
import com.ttn.ecommerce.shared.event.events.PaymentCompletedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentFailedEvent;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PaymentService {

  private final PaymentJpaRepository      paymentRepository;
  private final PaymentEventJpaRepository paymentEventRepository;
  private final VNPayService              vnPayService;
  private final EventPublisherPort eventPublisher;
  private final OrderPort                 orderPort;

  // ── Khởi tạo thanh toán ───────────────────────────────
  public PaymentResponse initiatePayment(UUID orderId,
          InitiatePaymentRequest request, String ipAddress) {

      // 1. Kiểm tra chưa có payment
      if (paymentRepository.existsByOrderId(orderId)) {
          throw new BusinessException(
              ErrorCode.PAYMENT_ALREADY_EXISTS);
      }

      // 2. Lấy order qua Port
      OrderPort.OrderSnapshot order = orderPort.getOrder(orderId);

      // 3. Tạo payment record
      Payment payment = new Payment();
      payment.setOrderId(orderId);
      payment.setAmount(order.totalAmount());
      payment.setMethod(request.method());

      String paymentUrl = null;

      switch (request.method()) {
          case VNPAY -> {
              paymentUrl = vnPayService.createPaymentUrl(
                  orderId,
                  order.totalAmount(),
                  "Thanh toan don hang " + orderId,
                  ipAddress
              );
              // VNPAY: chờ callback mới update status
          }
          case COD -> {
              // COD: completed ngay lập tức
              payment.setStatus(Payment.PaymentStatus.COMPLETED);
              payment.setPaidAt(LocalDateTime.now());
          }
      }

      Payment saved = paymentRepository.save(payment);

      // 4. Ghi audit log
      logEvent(saved, "INITIATED",
          String.format("{\"method\":\"%s\",\"orderId\":\"%s\"}",
              request.method(), orderId));

      // 5. COD → publish PaymentCompletedEvent ngay
      if (request.method() == Payment.PaymentMethod.COD) {
          publishCompleted(saved, order.items());
          logEvent(saved, "CONFIRMED",
              "{\"method\":\"COD\",\"auto\":true}");
      }

      log.info("Payment initiated: {} method: {}",
                saved.getId(), request.method());

      return PaymentResponse.from(saved, paymentUrl);
  }

  // ── VNPay Callback ────────────────────────────────────
  public void handleVNPayCallback(Map<String, String> params) {

      // 1. Verify signature — quan trọng nhất
      if (!vnPayService.verifyCallback(params)) {
          log.warn("Invalid VNPay signature");
          throw new BusinessException(ErrorCode.INVALID_PAYMENT_SIGN);
      }

      // 2. Tìm payment theo txnRef
      String txnRef = params.get("vnp_TxnRef");
      Payment payment = findPaymentByTxnRef(txnRef);

      // 3. Tránh xử lý 2 lần (idempotent)
      if (payment.getStatus() != Payment.PaymentStatus.PENDING) {
          log.warn("Payment already processed: {}", payment.getId());
          return;
      }

      // 4. Lưu raw callback
      logEvent(payment, "CALLBACK_RECEIVED",
          mapToJson(params));

      // 5. Lấy items từ order qua Port
      OrderPort.OrderSnapshot order =
          orderPort.getOrder(payment.getOrderId());

      // 6. Xử lý kết quả
      if (vnPayService.isSuccess(params)) {
          payment.setStatus(Payment.PaymentStatus.COMPLETED);
          payment.setProviderTxId(params.get("vnp_TransactionNo"));
          payment.setProviderResponse(mapToJson(params));
          payment.setPaidAt(LocalDateTime.now());
          payment.setUpdatedAt(LocalDateTime.now());
          paymentRepository.save(payment);

          logEvent(payment, "CONFIRMED",
              String.format("{\"transactionNo\":\"%s\"}",
                  params.get("vnp_TransactionNo")));

          publishCompleted(payment, order.items());

          log.info("VNPay payment completed: {}", payment.getId());

      } else {
          payment.setStatus(Payment.PaymentStatus.FAILED);
          payment.setUpdatedAt(LocalDateTime.now());
          paymentRepository.save(payment);

          logEvent(payment, "FAILED",
              String.format("{\"responseCode\":\"%s\"}",
                  params.get("vnp_ResponseCode")));

          publishFailed(payment, order.items());

          log.warn("VNPay payment failed: {} code: {}",
              payment.getId(), params.get("vnp_ResponseCode"));
      }
  }

  // ── Query ─────────────────────────────────────────────
  @Transactional(readOnly = true)
  public PaymentResponse getPayment(UUID orderId) {
    Payment payment = paymentRepository.findByOrderId(orderId)
        .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));
    return PaymentResponse.from(payment, null);
  }

  // ── Helpers ───────────────────────────────────────────

  // Publish với đầy đủ paymentId + orderId + items
  private void publishCompleted(Payment payment,
                                  List<EventItemInfo> items) {
    eventPublisher.publish(new PaymentCompletedEvent(
      payment.getId(),     
      payment.getOrderId(),
      items
    ));
  }

  private void publishFailed(Payment payment,
                              List<EventItemInfo> items) {
    eventPublisher.publish(new PaymentFailedEvent(
      payment.getId(),     
      payment.getOrderId(),
      items
    ));
  }

  private void logEvent(Payment payment,
                          String type, String payload) {
    PaymentEvent event = new PaymentEvent();
    event.setPayment(payment);
    event.setEventType(PaymentEvent.EventType.valueOf(type));
    event.setPayload(payload);
    paymentEventRepository.save(event);
  }

  private Payment findPaymentByTxnRef(String txnRef) {
    // TxnRef = 16 ký tự đầu của orderId 
    return paymentRepository.findAll().stream()
        .filter(p -> p.getOrderId().toString()
          .replace("-", "")
          .startsWith(txnRef))
        .findFirst()
        .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));
  }

  private String mapToJson(Map<String, String> map) {
    try {
      return new com.fasterxml.jackson.databind
          .ObjectMapper().writeValueAsString(map);
    } catch (Exception e) {
      return "{}";
    }
  }
}