package com.rex.preorder.repo;

import com.rex.preorder.entity.ProductEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {
  List<ProductEntity> findAllByTenantIdAndActiveTrueOrderByCreatedAtDesc(UUID tenantId);
  Optional<ProductEntity> findByTenantIdAndSlug(UUID tenantId, String slug);
  boolean existsByTenantIdAndSlug(UUID tenantId, String slug);
}
