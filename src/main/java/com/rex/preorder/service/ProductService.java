package com.rex.preorder.service;

import com.rex.preorder.dto.ProductDto;
import com.rex.preorder.dto.ProductCreateRequest;
import com.rex.preorder.dto.ProductUpdateRequest;
import com.rex.preorder.entity.ProductEntity;
import com.rex.preorder.entity.TenantEntity;
import com.rex.preorder.repo.ProductRepository;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {
  private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
  private final ProductRepository productRepository;
  private final TenantResolver tenantResolver;

  public ProductService(ProductRepository productRepository, TenantResolver tenantResolver) {
    this.productRepository = productRepository;
    this.tenantResolver = tenantResolver;
  }

  public List<ProductDto> listActiveProducts(String tenantSlug) {
    TenantEntity tenant = tenantResolver.resolveTenant(tenantSlug);
    return productRepository.findAllByTenantIdAndActiveTrueOrderByCreatedAtDesc(tenant.getId()).stream()
        .map(ProductService::toDto)
        .toList();
  }

  public ProductDto getActiveProduct(String tenantSlug, String productSlug) {
    TenantEntity tenant = tenantResolver.resolveTenant(tenantSlug);
    ProductEntity product = productRepository.findByTenantIdAndSlug(tenant.getId(), productSlug)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    if (!product.isActive()) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
    }
    return toDto(product);
  }

  public ProductDto createProduct(TenantEntity tenant, ProductCreateRequest request) {
    boolean exists = productRepository.existsByTenantIdAndSlug(tenant.getId(), request.slug());
    if (exists) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Product slug already exists");
    }
    ProductEntity product = new ProductEntity();
    product.setTenant(tenant);
    product.setSlug(request.slug());
    product.setTitle(request.title());
    product.setDescription(request.description());
    product.setPriceAmount(request.priceAmount());
    product.setCurrency(request.currency().toUpperCase());
    product.setActive(request.active());
    ProductEntity saved = productRepository.save(product);
    logger.info("Created product id={} tenantId={} slug={}", saved.getId(), tenant.getId(), saved.getSlug());
    return toDto(saved);
  }

  public ProductDto updateProduct(TenantEntity tenant, UUID productId, ProductUpdateRequest request) {
    ProductEntity product = productRepository.findById(productId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    if (!product.getTenant().getId().equals(tenant.getId())) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
    }
    if (request.title() != null) {
      product.setTitle(request.title());
    }
    if (request.description() != null) {
      product.setDescription(request.description());
    }
    if (request.priceAmount() != null) {
      product.setPriceAmount(request.priceAmount());
    }
    if (request.currency() != null) {
      product.setCurrency(request.currency().toUpperCase());
    }
    if (request.active() != null) {
      product.setActive(request.active());
    }
    ProductEntity saved = productRepository.save(product);
    logger.info("Updated product id={} tenantId={}", saved.getId(), tenant.getId());
    return toDto(saved);
  }

  private static ProductDto toDto(ProductEntity product) {
    return new ProductDto(
        product.getId(),
        product.getSlug(),
        product.getTitle(),
        product.getDescription(),
        product.getPriceAmount(),
        product.getCurrency()
    );
  }
}
