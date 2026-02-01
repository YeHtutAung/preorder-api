package com.rex.preorder.controller;

import com.rex.preorder.dto.TenantCreateRequest;
import com.rex.preorder.dto.TenantResponse;
import com.rex.preorder.dto.TenantUpdateRequest;
import com.rex.preorder.entity.TenantEntity;
import com.rex.preorder.security.PlatformOwnerGuard;
import com.rex.preorder.service.TenantService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform/tenants")
public class PlatformTenantController {
  private final TenantService tenantService;
  private final PlatformOwnerGuard platformOwnerGuard;

  public PlatformTenantController(TenantService tenantService, PlatformOwnerGuard platformOwnerGuard) {
    this.tenantService = tenantService;
    this.platformOwnerGuard = platformOwnerGuard;
  }

  @GetMapping
  public List<TenantResponse> list(Authentication authentication) {
    platformOwnerGuard.requireOwner(authentication);
    return tenantService.listAll().stream()
        .map(PlatformTenantController::toResponse)
        .toList();
  }

  @PostMapping
  public TenantResponse create(@Valid @RequestBody TenantCreateRequest request, Authentication authentication) {
    platformOwnerGuard.requireOwner(authentication);
    TenantEntity tenant = tenantService.createTenant(request);
    return toResponse(tenant);
  }

  @PatchMapping("/{tenantId}")
  public TenantResponse update(@PathVariable UUID tenantId,
      @Valid @RequestBody TenantUpdateRequest request,
      Authentication authentication) {
    platformOwnerGuard.requireOwner(authentication);
    TenantEntity tenant = tenantService.updateTenant(tenantId, request);
    return toResponse(tenant);
  }

  private static TenantResponse toResponse(TenantEntity tenant) {
    return new TenantResponse(
        tenant.getId(),
        tenant.getSlug(),
        tenant.getName(),
        tenant.getStatus(),
        tenant.getCreatedAt()
    );
  }
}
