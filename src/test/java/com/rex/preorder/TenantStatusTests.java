package com.rex.preorder;

import com.rex.preorder.entity.TenantStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class TenantStatusTests extends IntegrationTestBase {

  @Test
  void platformOwnerCanSuspendTenant() throws Exception {
    var tenant = createTenant(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), "tenant-a", "Tenant A",
        TenantStatus.APPROVED);

    String payload = "{\"status\":\"SUSPENDED\"}";
    mockMvc.perform(patch("/api/platform/tenants/{tenantId}", tenant.getId())
            .with(loginAsPlatformOwner())
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isOk());

    var reloaded = tenantRepository.findById(tenant.getId()).orElseThrow();
    assertThat(reloaded.getStatus()).isEqualTo(TenantStatus.SUSPENDED);
  }

  @Test
  void nonOwnerCannotSuspendTenant() throws Exception {
    var tenant = createTenant(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"), "tenant-b", "Tenant B",
        TenantStatus.APPROVED);

    String payload = "{\"status\":\"SUSPENDED\"}";
    mockMvc.perform(patch("/api/platform/tenants/{tenantId}", tenant.getId())
            .with(loginAsSeller(SELLER_B_SUB))
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isForbidden());
  }

  @Test
  void rejectsInvalidTenantStatusValues() throws Exception {
    var tenant = createTenant(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc"), "tenant-c", "Tenant C",
        TenantStatus.APPROVED);

    String payload = "{\"status\":\"PENDING\"}";
    mockMvc.perform(patch("/api/platform/tenants/{tenantId}", tenant.getId())
            .with(loginAsPlatformOwner())
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isBadRequest());
  }
}
