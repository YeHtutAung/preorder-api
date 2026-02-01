package com.rex.preorder.dto;

import com.rex.preorder.entity.TenantStatus;
import java.time.Instant;
import java.util.UUID;

public record TenantResponse(
    UUID id,
    String slug,
    String name,
    TenantStatus status,
    Instant createdAt
) {}
