package com.ttn.ecommerce.modules.order.application;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.order.application.dto.request.AddToCartRequest;
import com.ttn.ecommerce.modules.order.application.dto.response.CartResponse;
import com.ttn.ecommerce.modules.order.application.dto.response.OrderResponse;
import com.ttn.ecommerce.modules.order.application.dto.request.PlaceOrderRequest;
import com.ttn.ecommerce.modules.order.application.dto.request.UpdateCartRequest;
import com.ttn.ecommerce.modules.order.application.port.CatalogPort;
import com.ttn.ecommerce.modules.order.application.port.InventoryPort;
import com.ttn.ecommerce.modules.order.application.port.UserPort;
import com.ttn.ecommerce.modules.order.domain.Cart;
import com.ttn.ecommerce.modules.order.domain.CartItem;
import com.ttn.ecommerce.modules.order.domain.Order;
import com.ttn.ecommerce.modules.order.domain.OrderItem;
import com.ttn.ecommerce.modules.order.domain.OrderStatusHistory;
import com.ttn.ecommerce.modules.order.infrastructure.CartItemJpaRepository;
import com.ttn.ecommerce.modules.order.infrastructure.CartJpaRepository;
import com.ttn.ecommerce.modules.order.infrastructure.OrderJpaRepository;
import com.ttn.ecommerce.shared.event.EventItemInfo;
import com.ttn.ecommerce.shared.event.EventPublisherPort;
import com.ttn.ecommerce.shared.event.events.OrderCancelledEvent;
import com.ttn.ecommerce.shared.event.events.OrderCreatedEvent;
import com.ttn.ecommerce.shared.event.events.OrderStatusChangedEvent;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OrderService {

  // ── Order repositories ─────────────────────────────────
  private final CartJpaRepository               cartRepository;
  private final CartItemJpaRepository           cartItemRepository;
  private final OrderJpaRepository              orderRepository;
  private final ShippingFeeCalculator shippingFeeCalculator;
  private final VoucherService voucherService;

  // ── Ports — giao tiếp với module khác ─────────────────
  private final InventoryPort inventoryPort;   
  private final CatalogPort   catalogPort;    
  private final UserPort      userPort;    

  // ── Event publisher ────────────────────────────────────
  private final EventPublisherPort eventPublisher;

  // ══════════════════════════════════════════════════════
  // CART
  // ══════════════════════════════════════════════════════

  @Transactional(readOnly = true)
  public CartResponse getCart(UUID userId) {
    Cart cart = getOrCreateCart(userId);
    return buildCartResponse(cart);
  }

  public CartResponse addToCart(UUID userId, AddToCartRequest request) {
    // Kiểm tra SKU tồn tại và còn hàng qua Port
    inventoryPort.checkAvailable(request.sku(), request.quantity());

    Cart cart = getOrCreateCart(userId);

    // Nếu SKU đã có → cộng thêm quantity
    CartItem item = cartItemRepository
      .findByCartIdAndSku(cart.getId(), request.sku())
      .orElseGet(() -> {
        CartItem newItem = new CartItem();
        newItem.setCart(cart);
        newItem.setSku(request.sku());
        newItem.setQuantity(0);
        cart.getItems().add(newItem);
        return newItem;
      });

    item.setQuantity(item.getQuantity() + request.quantity());
    cartItemRepository.save(item);
    cart.setUpdatedAt(LocalDateTime.now());
    cartRepository.save(cart);

    return buildCartResponse(cart);
  }

  public CartResponse updateCartItem(UUID userId, String sku, UpdateCartRequest request) {
    Cart cart = getOrCreateCart(userId);
    CartItem item = cartItemRepository
      .findByCartIdAndSku(cart.getId(), sku)
      .orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));

    item.setQuantity(request.quantity());
    cartItemRepository.save(item);

    return buildCartResponse(cart);
  }

  public void removeFromCart(UUID userId, String sku) {
    Cart cart = getOrCreateCart(userId);
    cartItemRepository.deleteByCartIdAndSku(cart.getId(), sku);
  }

  public void clearCart(UUID userId) {
    Cart cart = getOrCreateCart(userId);
    cart.getItems().clear();
    cartRepository.save(cart);
  }

  // ══════════════════════════════════════════════════════
  // ORDER
  // ══════════════════════════════════════════════════════

  public OrderResponse placeOrder(UUID userId, PlaceOrderRequest request) {
    // 1. Kiểm tra giỏ hàng
    Cart cart = cartRepository.findByUserId(userId)
        .orElseThrow(() -> new BusinessException(ErrorCode.CART_EMPTY));

    if (cart.getItems().isEmpty()) {
        throw new BusinessException(ErrorCode.CART_EMPTY);
    }

    // 2. Lấy địa chỉ qua UserPort
    UserPort.AddressSnapshot address =
        userPort.getAddress(request.addressId(), userId);

    // 3. Build order items — check stock & snapshot qua Port
    List<OrderItem> orderItems = new ArrayList<>();
    BigDecimal subtotal = BigDecimal.ZERO;

    for (CartItem cartItem : cart.getItems()) {

      // Kiểm tra tồn kho qua InventoryPort
      inventoryPort.checkAvailable(
        cartItem.getSku(), cartItem.getQuantity());

      // Lấy thông tin sản phẩm qua CatalogPort — snapshot
      CatalogPort.VariantSnapshot variant =
        catalogPort.getVariantBySku(cartItem.getSku());

      BigDecimal itemTotal = variant.price()
        .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

      OrderItem orderItem = new OrderItem();
      orderItem.setSku(variant.sku());
      orderItem.setProductId(variant.productId());
      orderItem.setProductName(variant.productName());
      orderItem.setVariantName(variant.variantName());
      orderItem.setImageUrl(variant.imageUrl());
      orderItem.setUnitPrice(variant.price());
      orderItem.setQuantity(cartItem.getQuantity());
      orderItem.setTotalPrice(itemTotal);

      orderItems.add(orderItem);
      subtotal = subtotal.add(itemTotal);
    }

    // 4. Tạo Order
    BigDecimal shippingFee    = shippingFeeCalculator.calculate(
        address.province(), subtotal);
    BigDecimal discountAmount = voucherService.calculateDiscount(
        request.voucherCode(), subtotal);
    BigDecimal totalAmount    = subtotal
      .add(shippingFee)
      .subtract(discountAmount);

    Order order = new Order();
    order.setUserId(userId);
    order.setShippingName(address.fullName());
    order.setShippingPhone(address.phone());
    order.setShippingAddress(address.fullAddress());
    order.setSubtotal(subtotal);
    order.setShippingFee(shippingFee);
    order.setDiscountAmount(discountAmount);
    order.setTotalAmount(totalAmount);
    order.setNote(request.note());
    order.setVoucherCode(request.voucherCode());

    orderItems.forEach(item -> item.setOrder(order));
    order.setItems(orderItems);
    order.getStatusHistories().add(buildHistory(
      order, null, Order.OrderStatus.PENDING_PAYMENT, "SYSTEM"));

    Order saved = orderRepository.save(order);

    // 5. Xóa giỏ hàng
    cart.getItems().clear();
    cartRepository.save(cart);

    // 6. Publish event → InventoryEventHandler tự reserve
    List<EventItemInfo> eventItems = orderItems.stream()
      .map(i -> new EventItemInfo(
        i.getSku(), i.getQuantity()))
      .toList();

    eventPublisher.publish(new OrderCreatedEvent(saved.getId(), userId, eventItems));

    voucherService.useVoucher(request.voucherCode());

    log.info("Order created: {}", saved.getId());
    return OrderResponse.from(saved);
  }

  public OrderResponse cancelOrder(UUID orderId, UUID userId) {
    Order order = orderRepository.findById(orderId)
      .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

    // Chỉ customer của đơn mới được hủy
    if (!order.getUserId().equals(userId)) {
        throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    // Chỉ hủy được khi chưa ship
    if (order.getStatus() != Order.OrderStatus.PENDING_PAYMENT
          && order.getStatus() != Order.OrderStatus.CONFIRMED) {
      throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL);
    }

    boolean wasConfirmed = order.getStatus() == Order.OrderStatus.CONFIRMED;
    Order.OrderStatus prevStatus = order.getStatus();

    order.setStatus(Order.OrderStatus.CANCELLED);
    order.setUpdatedAt(LocalDateTime.now());
    order.getStatusHistories().add(buildHistory(
      order, prevStatus, Order.OrderStatus.CANCELLED, "CUSTOMER"));

    orderRepository.save(order);

    // Publish event → InventoryEventHandler tự release/restore
    List<EventItemInfo> items = order.getItems().stream()
      .map(i -> new EventItemInfo(i.getSku(), i.getQuantity()))
      .toList();

    eventPublisher.publish(new OrderCancelledEvent(
      orderId, 
      items, 
      wasConfirmed
    ));

    //notification
    eventPublisher.publish(new OrderStatusChangedEvent(
      orderId, 
      userId, 
      prevStatus.name(), 
      Order.OrderStatus.CANCELLED.name(), 
      "Đơn hàng đã bị hủy"
    ));

    log.info("Order cancelled: {}", orderId);
    return OrderResponse.from(order);
  }

  @Transactional(readOnly = true)
  public Page<OrderResponse> getMyOrders(UUID userId, Pageable pageable) {
    return orderRepository
      .findAllByUserIdOrderByCreatedAtDesc(userId, pageable)
      .map(OrderResponse::from);
  }

  @Transactional(readOnly = true)
  public OrderResponse getOrderById(UUID orderId, UUID userId) {
    Order order = orderRepository.findById(orderId)
      .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

    if (!order.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    return OrderResponse.from(order);
  }

  // ── Admin ─────────────────────────────────────────────

  @Transactional(readOnly = true)
  public Page<OrderResponse> getAllOrders(Order.OrderStatus status, Pageable pageable) {
    if (status != null) {
      return orderRepository
        .findAllByStatusOrderByCreatedAtDesc(status, pageable)
        .map(OrderResponse::from);
    }
    return orderRepository.findAll(pageable).map(OrderResponse::from);
  }

  @Transactional(readOnly = true)
  public OrderResponse getAdminOrderById(UUID orderId) {
    Order order = orderRepository.findById(orderId)
      .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
    return OrderResponse.from(order);
  }

  //admin update order status
  public OrderResponse updateOrderStatus(UUID orderId, Order.OrderStatus newStatus, String note) {
    Order order = orderRepository.findById(orderId)
      .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

    Order.OrderStatus prev = order.getStatus();
    order.setStatus(newStatus);
    order.setUpdatedAt(LocalDateTime.now());
    order.getStatusHistories().add(
        buildHistory(order, prev, newStatus, "ADMIN"));
      
    eventPublisher.publish(new OrderStatusChangedEvent(
      orderId, 
      order.getUserId(), 
      prev.name(), 
      newStatus.name(), 
      note
    ));

    return OrderResponse.from(orderRepository.save(order));
  }

  // ══════════════════════════════════════════════════════
  // HELPERS
  // ══════════════════════════════════════════════════════

  private Cart getOrCreateCart(UUID userId) {
    return cartRepository.findByUserId(userId).orElseGet(() -> {
      Cart cart = new Cart();
      cart.setUserId(userId);
      return cartRepository.save(cart);
    });
  }

  private CartResponse buildCartResponse(Cart cart) {
    List<CartResponse.CartItemResponse> items = cart.getItems()
      .stream()
      .map(CartResponse.CartItemResponse::from)
      .toList();

    // Tính total qua CatalogPort
    BigDecimal total = cart.getItems().stream()
      .map(item -> {
        try {
          CatalogPort.VariantSnapshot v =
            catalogPort.getVariantBySku(item.getSku());
          return v.price().multiply(
            BigDecimal.valueOf(item.getQuantity()));
        } catch (BusinessException e) {
          return BigDecimal.ZERO; // SKU không còn tồn tại
        }
      })
      .reduce(BigDecimal.ZERO, BigDecimal::add);

    return new CartResponse(cart.getId(), items, total);
  }

  private OrderStatusHistory buildHistory(Order order, Order.OrderStatus from, Order.OrderStatus to, String by) {
    OrderStatusHistory h = new OrderStatusHistory();
    h.setOrder(order);
    h.setFromStatus(from);
    h.setToStatus(to);
    h.setCreatedBy(by);
    return h;
  }

  // order event handler
  public void confirmOrder(UUID orderId) {
    updateOrderStatus(orderId,
      Order.OrderStatus.CONFIRMED, "Thanh toán thành công", "SYSTEM");
  }

  public void cancelOrderBySystem(UUID orderId) {
    updateOrderStatus(orderId,
      Order.OrderStatus.CANCELLED, "Thanh toán thất bại", "SYSTEM");
  }

  private void updateOrderStatus(UUID orderId, Order.OrderStatus newStatus, String note, String by) {
    orderRepository.findById(orderId).ifPresent(order -> {
      Order.OrderStatus prev = order.getStatus();
      order.setStatus(newStatus);
      order.setUpdatedAt(LocalDateTime.now());

      OrderStatusHistory history = new OrderStatusHistory();
      history.setOrder(order);
      history.setFromStatus(prev);
      history.setToStatus(newStatus);
      history.setNote(note);
      history.setCreatedBy(by);
      history.setCreatedAt(LocalDateTime.now());

      order.getStatusHistories().add(history);
      orderRepository.save(order);
    });
  }
}