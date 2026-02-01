package com.rex.preorder.service;

import com.rex.preorder.dto.TenantCreateRequest;
import com.rex.preorder.dto.TenantUpdateRequest;
import com.rex.preorder.entity.TenantEntity;
import com.rex.preorder.entity.TenantStatus;
import com.rex.preorder.repo.TenantRepository;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TenantService {
  private static final Logger logger = LoggerFactory.getLogger(TenantService.class);
  private final TenantRepository tenantRepository;

  public TenantService(TenantRepository tenantRepository) {
    this.tenantRepository = tenantRepository;
  }

  public List<TenantEntity> listAll() {
    return tenantRepository.findAll();
  }

  public TenantEntity createTenant(TenantCreateRequest request) {
    if (tenantRepository.existsBySlug(request.slug())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Tenant slug already exists");
    }
    TenantEntity tenant = new TenantEntity();
    tenant.setSlug(request.slug());
    tenant.setName(request.name());
    tenant.setStatus(request.status() == null ? TenantStatus.PENDING : request.status());
    TenantEntity saved = tenantRepository.save(tenant);
    logger.info("Created tenant slug={} status={}", saved.getSlug(), saved.getStatus());
    return saved;
  }

  public TenantEntity createTenant(String slug, String name, TenantStatus status) {
    if (tenantRepository.existsBySlug(slug)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Tenant slug already exists");
    }
    TenantEntity tenant = new TenantEntity();
    tenant.setSlug(slug);
    tenant.setName(name);
    tenant.setStatus(status == null ? TenantStatus.PENDING : status);
    TenantEntity saved = tenantRepository.save(tenant);
    logger.info("Created tenant slug={} status={}", saved.getSlug(), saved.getStatus());
    return saved;
  }

  public TenantEntity updateTenant(UUID tenantId, TenantUpdateRequest request) {
    TenantEntity tenant = tenantRepository.findById(tenantId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found"));
    if (request.name() != null) {
      tenant.setName(request.name());
    }
    if (request.status() != null) {
      tenant.setStatus(request.status());
    }
    TenantEntity saved = tenantRepository.save(tenant);
    logger.info("Updated tenant id={} status={}", saved.getId(), saved.getStatus());
    return saved;
  }
}
