package com.rex.preorder.service;

import com.rex.preorder.entity.TenantEntity;
import com.rex.preorder.repo.TenantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class TenantResolver {
  private final TenantRepository tenantRepository;

  public TenantResolver(TenantRepository tenantRepository) {
    this.tenantRepository = tenantRepository;
  }

  public TenantEntity resolveTenant(String tenantSlug) {
    return tenantRepository.findBySlug(tenantSlug)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found"));
  }
}
