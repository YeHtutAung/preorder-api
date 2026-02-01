package com.rex.preorder.dto;

import com.rex.preorder.entity.TenantRole;
import java.util.UUID;

public record TenantMembershipDto(
    UUID tenantId,
    String tenantSlug,
    String tenantName,
    TenantRole role
) {}
