package com.rex.preorder.dto;

import com.rex.preorder.entity.TenantStatus;
import jakarta.validation.constraints.Size;

public record TenantUpdateRequest(
    @Size(max = 200) String name,
    TenantStatus status
) {}
