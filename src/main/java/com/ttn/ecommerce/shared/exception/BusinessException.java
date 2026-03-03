package com.ttn.ecommerce.shared.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
 
  private final ErrorCode errorCode;

  public BusinessException(ErrorCode errorCode) {
    super(errorCode.getMessage());
    this.errorCode = errorCode;
  }

  // Constructor với message tùy chỉnh (VD: thêm tên sản phẩm vào message)
  public BusinessException(ErrorCode errorCode, String customMessage) {
    super(customMessage);
    this.errorCode = errorCode;
  }
}

