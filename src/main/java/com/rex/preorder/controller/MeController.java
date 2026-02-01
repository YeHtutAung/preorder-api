package com.rex.preorder.controller;

import com.rex.preorder.dto.TenantMembershipDto;
import com.rex.preorder.entity.TenantUserEntity;
import com.rex.preorder.service.TenantAccessService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class MeController {
  private final TenantAccessService tenantAccessService;

  public MeController(TenantAccessService tenantAccessService) {
    this.tenantAccessService = tenantAccessService;
  }

  @GetMapping("/tenants")
  public List<TenantMembershipDto> listTenants(Authentication authentication) {
    return tenantAccessService.listMyTenants(authentication).stream()
        .map(MeController::toDto)
        .toList();
  }

  private static TenantMembershipDto toDto(TenantUserEntity tenantUser) {
    return new TenantMembershipDto(
        tenantUser.getTenant().getId(),
        tenantUser.getTenant().getSlug(),
        tenantUser.getTenant().getName(),
        tenantUser.getRole()
    );
  }
}
