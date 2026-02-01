package com.rex.preorder.controller;

import com.rex.preorder.dto.TenantCreateRequest;
import com.rex.preorder.dto.TenantResponse;
import com.rex.preorder.entity.TenantEntity;
import com.rex.preorder.entity.TenantRole;
import com.rex.preorder.entity.TenantStatus;
import com.rex.preorder.entity.TenantUserEntity;
import com.rex.preorder.repo.TenantUserRepository;
import com.rex.preorder.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenants")
public class SelfServeTenantController {
  private final TenantService tenantService;
  private final TenantUserRepository tenantUserRepository;

  public SelfServeTenantController(TenantService tenantService, TenantUserRepository tenantUserRepository) {
    this.tenantService = tenantService;
    this.tenantUserRepository = tenantUserRepository;
  }

  @PostMapping("/self-serve")
  public TenantResponse selfServe(@Valid @RequestBody TenantCreateRequest request, Authentication authentication) {
    TenantEntity tenant = tenantService.createTenant(request.slug(), request.name(), TenantStatus.PENDING);
    TenantUserEntity tenantUser = new TenantUserEntity();
    tenantUser.setTenant(tenant);
    tenantUser.setUserSub(extractSubject(authentication));
    tenantUser.setRole(TenantRole.TENANT_ADMIN);
    tenantUserRepository.save(tenantUser);
    return new TenantResponse(
        tenant.getId(),
        tenant.getSlug(),
        tenant.getName(),
        tenant.getStatus(),
        tenant.getCreatedAt()
    );
  }

  private String extractSubject(Authentication authentication) {
    if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
      throw new org.springframework.security.access.AccessDeniedException("JWT authentication required");
    }
    return jwtAuth.getToken().getSubject();
  }
}
