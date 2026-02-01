package com.rex.preorder.repo;

import com.rex.preorder.entity.OrderEntity;
import com.rex.preorder.entity.OrderStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
  Optional<OrderEntity> findByTenantIdAndOrderCode(UUID tenantId, String orderCode);
  Page<OrderEntity> findAllByTenantId(UUID tenantId, Pageable pageable);
  Page<OrderEntity> findAllByTenantIdAndStatus(UUID tenantId, OrderStatus status, Pageable pageable);
  boolean existsByOrderCode(String orderCode);
}
