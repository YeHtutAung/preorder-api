package com.rex.preorder.dto;

import com.rex.preorder.entity.OrderStatus;
import java.time.Instant;
import java.util.UUID;

public record OrderAdminResponse(
    UUID orderId,
    String orderCode,
    OrderStatus status,
    Instant createdAt,
    OrderProductDto product,
    String customerName,
    String paymentReference,
    String adminNote
) {}
