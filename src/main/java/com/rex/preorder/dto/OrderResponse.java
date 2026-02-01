package com.rex.preorder.dto;

import com.rex.preorder.entity.OrderStatus;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
    UUID orderId,
    String orderCode,
    OrderStatus status,
    Instant createdAt,
    OrderProductDto product,
    String customerName
) {}
