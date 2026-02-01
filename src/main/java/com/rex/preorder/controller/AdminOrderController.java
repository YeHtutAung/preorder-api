package com.rex.preorder.controller;

import com.rex.preorder.dto.OrderAdminResponse;
import com.rex.preorder.dto.OrderStatusUpdateRequest;
import com.rex.preorder.entity.OrderStatus;
import com.rex.preorder.service.OrderService;
import com.rex.preorder.service.TenantAccessService;
import com.rex.preorder.service.TenantResolver;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/t/{tenantSlug}/admin/orders")
public class AdminOrderController {
  private final TenantResolver tenantResolver;
  private final TenantAccessService tenantAccessService;
  private final OrderService orderService;

  public AdminOrderController(TenantResolver tenantResolver,
      TenantAccessService tenantAccessService,
      OrderService orderService) {
    this.tenantResolver = tenantResolver;
    this.tenantAccessService = tenantAccessService;
    this.orderService = orderService;
  }

  @GetMapping
  public Page<OrderAdminResponse> list(@PathVariable String tenantSlug,
      @RequestParam(required = false) OrderStatus status,
      Pageable pageable,
      Authentication authentication) {
    tenantAccessService.requireTenantAdmin(tenantResolver.resolveTenant(tenantSlug).getId(), authentication);
    return orderService.listOrders(tenantSlug, status, pageable);
  }

  @PatchMapping("/{orderId}")
  public OrderAdminResponse update(@PathVariable String tenantSlug,
      @PathVariable UUID orderId,
      @Valid @RequestBody OrderStatusUpdateRequest request,
      Authentication authentication) {
    tenantAccessService.requireTenantAdmin(tenantResolver.resolveTenant(tenantSlug).getId(), authentication);
    return orderService.updateOrderStatus(tenantSlug, orderId, request);
  }
}
