package com.rex.preorder;

import com.rex.preorder.entity.TenantStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class SellerAccessTests extends IntegrationTestBase {

  @Test
  void sellerCanAccessAdminPortalWhenTenantApproved() throws Exception {
    var tenantA = createTenant(UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff"), "tenant-a", "Tenant A",
        TenantStatus.APPROVED);
    assignTenantAdmin(tenantA, SELLER_A_SUB);

    mockMvc.perform(get("/api/t/{tenantSlug}/admin/orders", tenantA.getSlug())
            .with(loginAsSeller(tenantA)))
        .andExpect(status().isOk());
  }

  @Test
  void sellerDeniedWhenTenantSuspended() throws Exception {
    var tenantA = createTenant(UUID.fromString("11111111-2222-3333-4444-555555555555"), "tenant-a", "Tenant A",
        TenantStatus.SUSPENDED);
    assignTenantAdmin(tenantA, SELLER_A_SUB);

    mockMvc.perform(get("/api/t/{tenantSlug}/admin/orders", tenantA.getSlug())
            .with(loginAsSeller(tenantA)))
        .andExpect(status().isForbidden());
  }

  @Test
  void sellerCannotAccessOtherTenantData() throws Exception {
    var tenantA = createTenant(UUID.fromString("66666666-7777-8888-9999-000000000000"), "tenant-a", "Tenant A",
        TenantStatus.APPROVED);
    var tenantB = createTenant(UUID.fromString("99999999-aaaa-bbbb-cccc-dddddddddddd"), "tenant-b", "Tenant B",
        TenantStatus.APPROVED);
    assignTenantAdmin(tenantA, SELLER_A_SUB);
    assignTenantAdmin(tenantB, SELLER_B_SUB);

    mockMvc.perform(get("/api/t/{tenantSlug}/admin/orders", tenantB.getSlug())
            .with(loginAsSeller(tenantA)))
        .andExpect(status().isForbidden());
  }
}
