package com.rex.preorder.controller;

import com.rex.preorder.dto.ProductCreateRequest;
import com.rex.preorder.dto.ProductDto;
import com.rex.preorder.dto.ProductUpdateRequest;
import com.rex.preorder.entity.TenantEntity;
import com.rex.preorder.service.ProductService;
import com.rex.preorder.service.TenantAccessService;
import com.rex.preorder.service.TenantResolver;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/t/{tenantSlug}/admin/products")
public class AdminProductController {
  private final TenantResolver tenantResolver;
  private final TenantAccessService tenantAccessService;
  private final ProductService productService;

  public AdminProductController(TenantResolver tenantResolver,
      TenantAccessService tenantAccessService,
      ProductService productService) {
    this.tenantResolver = tenantResolver;
    this.tenantAccessService = tenantAccessService;
    this.productService = productService;
  }

  @PostMapping
  public ProductDto create(@PathVariable String tenantSlug,
      @Valid @RequestBody ProductCreateRequest request,
      Authentication authentication) {
    TenantEntity tenant = tenantResolver.resolveTenant(tenantSlug);
    tenantAccessService.requireTenantAdmin(tenant.getId(), authentication);
    return productService.createProduct(tenant, request);
  }

  @PatchMapping("/{productId}")
  public ProductDto update(@PathVariable String tenantSlug,
      @PathVariable UUID productId,
      @Valid @RequestBody ProductUpdateRequest request,
      Authentication authentication) {
    TenantEntity tenant = tenantResolver.resolveTenant(tenantSlug);
    tenantAccessService.requireTenantAdmin(tenant.getId(), authentication);
    return productService.updateProduct(tenant, productId, request);
  }
}
