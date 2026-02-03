package com.rex.preorder;

import com.rex.preorder.entity.TenantStatus;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class TenantCreationTests extends IntegrationTestBase {

  @Test
  void platformOwnerCanCreateTenant_defaultApproved() throws Exception {
    var response = createTenantAsOwner("tenant-a", "Tenant A");
    assertThat(response.status()).isEqualTo(TenantStatus.APPROVED);
    assertThat(response.slug()).isEqualTo("tenant-a");
  }

  @Test
  void nonOwnerCannotCreateTenant_forbidden() throws Exception {
    String payload = objectMapper.writeValueAsString(new TenantPayload("tenant-b", "Tenant B"));
    mockMvc.perform(post("/api/platform/tenants")
            .with(loginAsSeller(SELLER_A_SUB))
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isForbidden());
  }

  @Test
  void unauthenticatedCannotCreateTenant_unauthorized() throws Exception {
    String payload = objectMapper.writeValueAsString(new TenantPayload("tenant-c", "Tenant C"));
    mockMvc.perform(post("/api/platform/tenants")
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void tenantSelfRegistrationEndpointsAreNotAvailable() throws Exception {
    mockMvc.perform(post("/api/tenants/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().is4xxClientError());
    mockMvc.perform(post("/api/tenants/self-serve")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().is4xxClientError());
  }

  private record TenantPayload(String slug, String name) {}
}
