package com.rex.preorder.service;

import com.rex.preorder.dto.OrderAdminResponse;
import com.rex.preorder.dto.OrderCreateRequest;
import com.rex.preorder.dto.OrderProductDto;
import com.rex.preorder.dto.OrderResponse;
import com.rex.preorder.dto.OrderStatusUpdateRequest;
import com.rex.preorder.entity.OrderEntity;
import com.rex.preorder.entity.OrderStatus;
import com.rex.preorder.entity.ProductEntity;
import com.rex.preorder.entity.TenantEntity;
import com.rex.preorder.repo.OrderRepository;
import com.rex.preorder.repo.ProductRepository;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {
  private static final int MAX_CODE_RETRIES = 5;
  private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

  private final OrderRepository orderRepository;
  private final ProductRepository productRepository;
  private final TenantResolver tenantResolver;
  private final OrderCodeGenerator orderCodeGenerator;

  public OrderService(OrderRepository orderRepository,
      ProductRepository productRepository,
      TenantResolver tenantResolver,
      OrderCodeGenerator orderCodeGenerator) {
    this.orderRepository = orderRepository;
    this.productRepository = productRepository;
    this.tenantResolver = tenantResolver;
    this.orderCodeGenerator = orderCodeGenerator;
  }

  public OrderResponse createOrder(String tenantSlug, OrderCreateRequest request) {
    TenantEntity tenant = tenantResolver.resolveTenant(tenantSlug);
    ProductEntity product = productRepository.findByTenantIdAndSlug(tenant.getId(), request.productSlug())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    if (!product.isActive()) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
    }

    OrderEntity order = new OrderEntity();
    order.setTenant(tenant);
    order.setProduct(product);
    order.setCustomerName(request.customerName());
    order.setCustomerEmail(request.customerEmail());
    order.setCustomerPhone(request.customerPhone());
    order.setStatus(OrderStatus.PENDING_PAYMENT);
    order.setOrderCode(generateUniqueCode(tenant.getSlug()));

    OrderEntity saved = orderRepository.save(order);
    logger.info("Created order id={} tenantId={} status={}", saved.getId(), tenant.getId(), saved.getStatus());
    return toResponse(saved);
  }

  public OrderResponse getOrderByCode(String tenantSlug, String orderCode) {
    TenantEntity tenant = tenantResolver.resolveTenant(tenantSlug);
    OrderEntity order = orderRepository.findByTenantIdAndOrderCode(tenant.getId(), orderCode)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    return toResponse(order);
  }

  public Page<OrderAdminResponse> listOrders(String tenantSlug, OrderStatus status, Pageable pageable) {
    TenantEntity tenant = tenantResolver.resolveTenant(tenantSlug);
    Page<OrderEntity> page = status == null
        ? orderRepository.findAllByTenantId(tenant.getId(), pageable)
        : orderRepository.findAllByTenantIdAndStatus(tenant.getId(), status, pageable);
    return page.map(OrderService::toAdminResponse);
  }

  public OrderAdminResponse updateOrderStatus(String tenantSlug, UUID orderId, OrderStatusUpdateRequest request) {
    TenantEntity tenant = tenantResolver.resolveTenant(tenantSlug);
    OrderEntity order = orderRepository.findById(orderId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    if (!order.getTenant().getId().equals(tenant.getId())) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
    }
    order.setStatus(request.status());
    if (request.paymentReference() != null) {
      order.setPaymentReference(request.paymentReference());
    }
    if (request.adminNote() != null) {
      order.setAdminNote(request.adminNote());
    }
    OrderEntity saved = orderRepository.save(order);
    logger.info("Updated order id={} tenantId={} status={}", saved.getId(), saved.getTenant().getId(), saved.getStatus());
    return toAdminResponse(saved);
  }

  private String generateUniqueCode(String tenantSlug) {
    for (int i = 0; i < MAX_CODE_RETRIES; i++) {
      String code = orderCodeGenerator.generateWithPrefix(tenantSlug);
      if (!orderRepository.existsByOrderCode(code)) {
        return code;
      }
    }
    throw new ResponseStatusException(HttpStatus.CONFLICT, "Could not generate order code");
  }

  private static OrderResponse toResponse(OrderEntity order) {
    ProductEntity product = order.getProduct();
    return new OrderResponse(
        order.getId(),
        order.getOrderCode(),
        order.getStatus(),
        order.getCreatedAt(),
        new OrderProductDto(
            product.getSlug(),
            product.getTitle(),
            product.getPriceAmount(),
            product.getCurrency()
        ),
        order.getCustomerName()
    );
  }

  private static OrderAdminResponse toAdminResponse(OrderEntity order) {
    ProductEntity product = order.getProduct();
    return new OrderAdminResponse(
        order.getId(),
        order.getOrderCode(),
        order.getStatus(),
        order.getCreatedAt(),
        new OrderProductDto(
            product.getSlug(),
            product.getTitle(),
            product.getPriceAmount(),
            product.getCurrency()
        ),
        order.getCustomerName(),
        order.getPaymentReference(),
        order.getAdminNote()
    );
  }
}
