package com.ttn.ecommerce.shared.idempotency;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class IdempotencyFilter extends OncePerRequestFilter {

  private final IdempotencyService idempotencyService;
  private final ObjectMapper       objectMapper;

  // Chỉ áp dụng cho POST endpoints này
  private static final Set<String> PROTECTED_PATHS = Set.of(
    "/api/v1/orders",
    "/api/v1/payments"
  );

  @Override
  protected void doFilterInternal(HttpServletRequest request,
          HttpServletResponse response, FilterChain chain)
          throws ServletException, IOException {

    String path = request.getRequestURI();
    String method = request.getMethod();

    // Chỉ xử lý POST request trên protected paths
    if (!"POST".equals(method)
            || !isProtectedPath(path)) {
        chain.doFilter(request, response);
        return;
    }

    String idempotencyKey =
        request.getHeader("Idempotency-Key");

    // Không có key → xử lý bình thường
    if (idempotencyKey == null
            || idempotencyKey.isBlank()) {
        chain.doFilter(request, response);
        return;
    }

    // Validate key format (phải là UUID)
    if (!isValidUUID(idempotencyKey)) {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setContentType("application/json");
        response.getWriter().write(
            "{\"message\":\"Idempotency-Key phải là UUID\"}");
        return;
    }

    // Kiểm tra đã xử lý chưa
    Optional<IdempotencyRecord> existing =
        idempotencyService.findExisting(idempotencyKey, path);

    if (existing.isPresent()) {
        // Đã xử lý rồi → trả về cached response
        IdempotencyRecord record = existing.get();
        log.info("Returning cached response for key: {}",
            idempotencyKey);

        response.setStatus(record.getHttpStatus());
        response.setContentType("application/json");
        response.setHeader("Idempotency-Replayed", "true");
        response.getWriter().write(record.getResponseBody());
        return;
    }

    // Chưa xử lý → wrap response để capture
    CachedResponseWrapper wrappedResponse = new CachedResponseWrapper(response);

    chain.doFilter(request, wrappedResponse);

    // Lưu result nếu thành công (2xx)
    int status = wrappedResponse.getStatus();
    String body = wrappedResponse.getCapturedBody();

    if (status >= 200 && status < 300) {
        idempotencyService.save(
            idempotencyKey, path, body, status);
    }

    // Ghi response thật ra
    response.setStatus(status);
    response.setContentType("application/json");
    response.getWriter().write(body);
  }

  private boolean isProtectedPath(String path) {
    return PROTECTED_PATHS.stream().anyMatch(path::startsWith);
  }

  private boolean isValidUUID(String value) {
    try {
      UUID.fromString(value);
      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    // Bỏ qua nếu chưa authenticate
    return SecurityContextHolder.getContext().getAuthentication() == null;
  }
}