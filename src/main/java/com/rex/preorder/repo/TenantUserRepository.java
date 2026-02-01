package com.rex.preorder.repo;

import com.rex.preorder.entity.TenantRole;
import com.rex.preorder.entity.TenantUserEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantUserRepository extends JpaRepository<TenantUserEntity, UUID> {
  boolean existsByTenantIdAndUserSubAndRole(UUID tenantId, String userSub, TenantRole role);
  List<TenantUserEntity> findAllByUserSub(String userSub);
}
