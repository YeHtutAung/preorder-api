package com.rex.preorder.dto;

import com.rex.preorder.entity.TenantStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TenantCreateRequest(
    @NotBlank(message = "slug is required") @Size(max = 120, message = "slug max length is 120") String slug,
    @NotBlank(message = "name is required") @Size(max = 200, message = "name max length is 200") String name,
    TenantStatus status
) {}
