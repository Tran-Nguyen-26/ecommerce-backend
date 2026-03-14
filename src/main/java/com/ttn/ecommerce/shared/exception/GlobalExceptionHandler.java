package com.ttn.ecommerce.shared.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
 
	// ── Business Exception ──────────────────────────────────
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ErrorResponse> handleBusiness(
				BusinessException ex, HttpServletRequest request) {
		log.warn("Business error: {} - {}", ex.getErrorCode().getCode(), ex.getMessage());
		return ResponseEntity
			.status(ex.getErrorCode().getHttpStatus())
			.body(ErrorResponse.of(ex.getErrorCode().getCode(),
															ex.getMessage(), request.getRequestURI()));
	}

	// ── Validation Exception ────────────────────────────────
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(
					MethodArgumentNotValidException ex, HttpServletRequest request) {
		String message = ex.getBindingResult().getFieldErrors().stream()
			.map(e -> e.getField() + ": " + e.getDefaultMessage())
			.collect(Collectors.joining(", "));
		return ResponseEntity.badRequest()
			.body(ErrorResponse.of("VALIDATION_ERROR", message, request.getRequestURI()));
	}

	// ── Access Denied ───────────────────────────────────────
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorResponse> handleAccessDenied(HttpServletRequest request) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN)
			.body(ErrorResponse.of("FORBIDDEN", "Bạn không có quyền thực hiện", request.getRequestURI()));
	}

	// ── Catch-all ───────────────────────────────────────────
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleAll(Exception ex, HttpServletRequest request) {
			log.error("Unexpected error", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			.body(ErrorResponse.of("INTERNAL_ERROR", "Lỗi hệ thống", request.getRequestURI()));
	}

	// ── Inner record ────────────────────────────────────────
	public record ErrorResponse(String code, String message, String path, LocalDateTime timestamp) {
		public static ErrorResponse of(String code, String message, String path) {
			return new ErrorResponse(code, message, path, LocalDateTime.now());
		}
	}

	@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
	public ResponseEntity<ErrorResponse> handleOptimisticLock(HttpServletRequest request) {
		log.warn("Optimistic lock conflict at: {}",
			request.getRequestURI());
		return ResponseEntity
			.status(HttpStatus.CONFLICT)  // 409
			.body(ErrorResponse.of(
				"CONFLICT",
				"Sản phẩm đang được nhiều người mua, " +
				"vui lòng thử lại",
				request.getRequestURI()));
	}
}

