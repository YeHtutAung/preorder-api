package com.rex.preorder.dto;

import com.rex.preorder.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderStatusUpdateRequest(
    @NotNull(message = "status is required") OrderStatus status,
    @Size(max = 200, message = "paymentReference max length is 200") String paymentReference,
    @Size(max = 1000, message = "adminNote max length is 1000") String adminNote
) {}
