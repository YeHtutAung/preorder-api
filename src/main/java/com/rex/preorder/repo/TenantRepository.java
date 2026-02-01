package com.rex.preorder.repo;

import com.rex.preorder.entity.TenantEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<TenantEntity, UUID> {
  Optional<TenantEntity> findBySlug(String slug);
  boolean existsBySlug(String slug);
}
