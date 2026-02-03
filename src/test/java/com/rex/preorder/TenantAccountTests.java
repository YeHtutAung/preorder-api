package com.rex.preorder;

import com.rex.preorder.entity.TenantStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class TenantAccountTests extends IntegrationTestBase {

  @Test
  void platformOwnerCanCreateSellerAccountForTenant_missingEndpoint() throws Exception {
    var tenant = createTenant(UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddddd"), "tenant-a", "Tenant A",
        TenantStatus.APPROVED);

    String payload = "{\"userSub\":\"seller-a\",\"role\":\"TENANT_ADMIN\"}";
    var result = mockMvc.perform(post("/api/platform/tenants/{tenantId}/accounts", tenant.getId())
            .with(loginAsPlatformOwner())
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andReturn();

    assertThat(result.getResponse().getStatus())
        .as("Missing endpoint. Expected POST /api/platform/tenants/{tenantId}/accounts guarded by PlatformOwnerGuard")
        .isEqualTo(HttpStatus.CREATED.value());
  }

  @Test
  void sellerCannotCreateAccounts_missingEndpoint() throws Exception {
    var tenant = createTenant(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee"), "tenant-b", "Tenant B",
        TenantStatus.APPROVED);

    String payload = "{\"userSub\":\"seller-b\",\"role\":\"TENANT_ADMIN\"}";
    var result = mockMvc.perform(post("/api/platform/tenants/{tenantId}/accounts", tenant.getId())
            .with(loginAsSeller(SELLER_B_SUB))
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andReturn();

    assertThat(result.getResponse().getStatus())
        .as("Missing endpoint/guard. Non-owners must be forbidden from creating accounts")
        .isEqualTo(HttpStatus.FORBIDDEN.value());
  }

  @Test
  void publicSellerSignupIsNotAvailable() throws Exception {
    mockMvc.perform(post("/api/tenants/tenant-a/accounts")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().is4xxClientError());
  }
}
