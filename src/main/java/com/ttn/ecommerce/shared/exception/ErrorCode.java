package com.ttn.ecommerce.shared.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
 
  // ── Auth ───────────────────────────────────────
  INVALID_CREDENTIALS   ("AUTH_001", "Email hoặc mật khẩu không đúng",    HttpStatus.UNAUTHORIZED),
  TOKEN_EXPIRED         ("AUTH_002", "Token đã hết hạn",                  HttpStatus.UNAUTHORIZED),
  TOKEN_INVALID         ("AUTH_003", "Token không hợp lệ",                HttpStatus.UNAUTHORIZED),
  RESET_TOKEN_INVALID   ("AUTH_004", "Token đã hết hạn hoặc không hợp lệ", HttpStatus.UNAUTHORIZED),
  UNAUTHORIZED          ("AUTH_005", "Bạn chưa đăng nhập",               HttpStatus.UNAUTHORIZED),
  FORBIDDEN             ("AUTH_006", "Bạn không có quyền thực hiện",     HttpStatus.FORBIDDEN),

  // ── User ───────────────────────────────────────
  USER_NOT_FOUND        ("USER_001", "Không tìm thấy người dùng",         HttpStatus.NOT_FOUND),
  EMAIL_ALREADY_EXISTS  ("USER_002", "Email đã được sử dụng",             HttpStatus.CONFLICT),
  ADDRESS_NOT_FOUND     ("USER_003", "Không tìm thấy địa chỉ",            HttpStatus.NOT_FOUND),
  PASSWORD_NOT_MATCH    ("USER_004", "Mật khẩu xác nhận không khớp",    HttpStatus.BAD_REQUEST),
  SAME_PASSWORD         ("USER_005", "Mật khẩu mới không được giống cũ", HttpStatus.BAD_REQUEST),

  // ── Catalog ────────────────────────────────────
  PRODUCT_NOT_FOUND     ("CAT_001",  "Không tìm thấy sản phẩm",           HttpStatus.NOT_FOUND),
  CATEGORY_NOT_FOUND    ("CAT_002",  "Không tìm thấy danh mục",           HttpStatus.NOT_FOUND),
  SLUG_ALREADY_EXISTS   ("CAT_003",  "Slug đã tồn tại",                   HttpStatus.CONFLICT),
  VARIANT_NOT_FOUND     ("CAT_004",  "Không tìm thấy biến thể",           HttpStatus.NOT_FOUND),

  // ── Inventory ──────────────────────────────────
  SKU_NOT_FOUND         ("INV_001",  "SKU không tồn tại trong kho",        HttpStatus.NOT_FOUND),
  OUT_OF_STOCK          ("INV_002",  "Sản phẩm không đủ số lượng",        HttpStatus.CONFLICT),

  // ── Order ──────────────────────────────────────
  ORDER_NOT_FOUND       ("ORD_001",  "Không tìm thấy đơn hàng",           HttpStatus.NOT_FOUND),
  CART_EMPTY            ("ORD_002",  "Giỏ hàng trống",                    HttpStatus.BAD_REQUEST),
  ORDER_CANNOT_CANCEL   ("ORD_003",  "Đơn hàng không thể hủy",            HttpStatus.UNPROCESSABLE_ENTITY),
  CART_ITEM_NOT_FOUND   ("ORD_004",  "Sản phẩm không có trong giỏ hàng", HttpStatus.NOT_FOUND),

  // ── Payment ────────────────────────────────────
  PAYMENT_NOT_FOUND     ("PAY_001",  "Không tìm thấy thông tin thanh toán", HttpStatus.NOT_FOUND),
  PAYMENT_ALREADY_EXISTS("PAY_002",  "Đơn hàng đã có giao dịch thanh toán", HttpStatus.CONFLICT),
  INVALID_PAYMENT_SIGN  ("PAY_003",  "Chữ ký thanh toán không hợp lệ",     HttpStatus.BAD_REQUEST),

  // ── File image ────────────────────────────────────
  FILE_UPLOAD_FAILED ("FILE_001", "Upload file thất bại",        HttpStatus.INTERNAL_SERVER_ERROR),
  FILE_EMPTY         ("FILE_002", "File không được để trống",     HttpStatus.BAD_REQUEST),
  FILE_TOO_LARGE     ("FILE_003", "File không được vượt quá 5MB", HttpStatus.BAD_REQUEST),
  FILE_INVALID_TYPE  ("FILE_004", "Chỉ chấp nhận file ảnh",      HttpStatus.BAD_REQUEST),

  // ── Voucher ────────────────────────────────────
  VOUCHER_NOT_FOUND    ("VOU_001", "Voucher không tồn tại",          HttpStatus.NOT_FOUND),
  VOUCHER_EXPIRED      ("VOU_002", "Voucher đã hết hạn hoặc hết lượt",HttpStatus.BAD_REQUEST),
  VOUCHER_MIN_ORDER    ("VOU_003", "Không đủ điều kiện dùng voucher", HttpStatus.BAD_REQUEST),
  VOUCHER_ALREADY_EXISTS("VOU_004","Mã voucher đã tồn tại",          HttpStatus.CONFLICT),

  // ── Review ────────────────────────────────────
  REVIEW_NOT_FOUND             ("REV_001", "Review không tồn tại",              HttpStatus.NOT_FOUND),
  REVIEW_ALREADY_EXISTS        ("REV_002", "Bạn đã review sản phẩm này rồi",    HttpStatus.CONFLICT),
  REVIEW_ORDER_NOT_DELIVERED   ("REV_003", "Chỉ review được sau khi nhận hàng", HttpStatus.BAD_REQUEST),
  REVIEW_PRODUCT_NOT_IN_ORDER  ("REV_004", "Sản phẩm không có trong đơn hàng", HttpStatus.NOT_FOUND),

  // ── Wishlist ────────────────────────────────────
  WISHLIST_ALREADY_EXISTS("WSH_001", "Sản phẩm đã có trong yêu thích", HttpStatus.CONFLICT),
  WISHLIST_NOT_FOUND("WSH_002", "Sản phẩm không có trong yêu thích", HttpStatus.NOT_FOUND);

  private final String code;
  private final String message;
  private final HttpStatus httpStatus;
}

