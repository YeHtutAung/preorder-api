package com.rex.preorder.service;

import com.rex.preorder.entity.TenantEntity;
import com.rex.preorder.entity.TenantRole;
import com.rex.preorder.entity.TenantStatus;
import com.rex.preorder.entity.TenantUserEntity;
import com.rex.preorder.repo.TenantRepository;
import com.rex.preorder.repo.TenantUserRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class TenantAccessService {
  private final TenantRepository tenantRepository;
  private final TenantUserRepository tenantUserRepository;

  public TenantAccessService(TenantRepository tenantRepository, TenantUserRepository tenantUserRepository) {
    this.tenantRepository = tenantRepository;
    this.tenantUserRepository = tenantUserRepository;
  }

  public void requireTenantAdmin(TenantEntity tenant, Authentication authentication) {
    if (tenant.getStatus() != TenantStatus.APPROVED) {
      throw new AccessDeniedException("Tenant is not approved");
    }
    String sub = extractSubject(authentication);
    boolean allowed = tenantUserRepository.existsByTenantIdAndUserSubAndRole(
        tenant.getId(), sub, TenantRole.TENANT_ADMIN);
    if (!allowed) {
      throw new AccessDeniedException("Tenant admin access required");
    }
  }

  public void requireTenantAdmin(UUID tenantId, Authentication authentication) {
    TenantEntity tenant = tenantRepository.findById(tenantId)
        .orElseThrow(() -> new AccessDeniedException("Tenant not found"));
    requireTenantAdmin(tenant, authentication);
  }

  public List<TenantUserEntity> listMyTenants(Authentication authentication) {
    String sub = extractSubject(authentication);
    return tenantUserRepository.findAllByUserSub(sub);
  }

  private String extractSubject(Authentication authentication) {
    if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
      throw new AccessDeniedException("JWT authentication required");
    }
    return jwtAuth.getToken().getSubject();
  }
}
