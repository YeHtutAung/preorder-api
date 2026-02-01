package com.rex.preorder.controller;

import com.rex.preorder.dto.OrderCreateRequest;
import com.rex.preorder.dto.OrderResponse;
import com.rex.preorder.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/t/{tenantSlug}/orders")
public class OrderController {
  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public OrderResponse create(@PathVariable String tenantSlug, @Valid @RequestBody OrderCreateRequest request) {
    return orderService.createOrder(tenantSlug, request);
  }

  @GetMapping("/by-code/{orderCode}")
  public OrderResponse getByCode(@PathVariable String tenantSlug, @PathVariable String orderCode) {
    return orderService.getOrderByCode(tenantSlug, orderCode);
  }
}
