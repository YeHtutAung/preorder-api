package com.rex.preorder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rex.preorder.dto.TenantResponse;
import com.rex.preorder.entity.TenantEntity;
import com.rex.preorder.entity.TenantRole;
import com.rex.preorder.entity.TenantStatus;
import com.rex.preorder.entity.TenantUserEntity;
import com.rex.preorder.repo.OrderRepository;
import com.rex.preorder.repo.ProductRepository;
import com.rex.preorder.repo.TenantRepository;
import com.rex.preorder.repo.TenantUserRepository;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestJwtConfig.class)
public abstract class IntegrationTestBase {
  protected static final String OWNER_SUB = "platform-owner";
  protected static final String SELLER_A_SUB = "seller-a";
  protected static final String SELLER_B_SUB = "seller-b";
  protected static final String RANDOM_SUB = "random-user";

  private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

  static {
    POSTGRES.start();
  }

  @DynamicPropertySource
  static void registerProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add("spring.datasource.driver-class-name", POSTGRES::getDriverClassName);
    registry.add("app.owner.subjects", () -> OWNER_SUB);
  }

  @Autowired
  protected MockMvc mockMvc;

  @Autowired
  protected ObjectMapper objectMapper;

  @Autowired
  protected OrderRepository orderRepository;

  @Autowired
  protected ProductRepository productRepository;

  @Autowired
  protected TenantRepository tenantRepository;

  @Autowired
  protected TenantUserRepository tenantUserRepository;

  @BeforeEach
  void cleanDatabase() {
    orderRepository.deleteAll();
    productRepository.deleteAll();
    tenantUserRepository.deleteAll();
    tenantRepository.deleteAll();
  }

  protected RequestPostProcessor loginAsPlatformOwner() {
    return jwt().jwt(jwt -> jwt.subject(OWNER_SUB));
  }

  protected RequestPostProcessor loginAsSeller(String subject) {
    return jwt().jwt(jwt -> jwt.subject(subject));
  }

  protected RequestPostProcessor loginAsSeller(TenantEntity tenant) {
    if ("tenant-a".equals(tenant.getSlug())) {
      return loginAsSeller(SELLER_A_SUB);
    }
    if ("tenant-b".equals(tenant.getSlug())) {
      return loginAsSeller(SELLER_B_SUB);
    }
    return loginAsSeller("seller-" + tenant.getSlug());
  }

  protected RequestPostProcessor loginAsRandomUser() {
    return jwt().jwt(jwt -> jwt.subject(RANDOM_SUB));
  }

  protected TenantResponse createTenantAsOwner(String slug, String name) throws Exception {
    String payload = objectMapper.writeValueAsString(new TenantCreatePayload(slug, name));
    MvcResult result = mockMvc.perform(post("/api/platform/tenants")
            .with(loginAsPlatformOwner())
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload))
        .andExpect(status().isOk())
        .andReturn();
    return objectMapper.readValue(result.getResponse().getContentAsString(), TenantResponse.class);
  }

  protected TenantEntity createTenant(UUID id, String slug, String name, TenantStatus status) {
    TenantEntity tenant = new TenantEntity();
    tenant.setId(id);
    tenant.setSlug(slug);
    tenant.setName(name);
    tenant.setStatus(status);
    tenant.setCreatedAt(Instant.now());
    return tenantRepository.save(tenant);
  }

  protected TenantUserEntity assignTenantAdmin(TenantEntity tenant, String userSub) {
    TenantUserEntity tenantUser = new TenantUserEntity();
    tenantUser.setTenant(tenant);
    tenantUser.setUserSub(userSub);
    tenantUser.setRole(TenantRole.TENANT_ADMIN);
    return tenantUserRepository.save(tenantUser);
  }

  private record TenantCreatePayload(String slug, String name) {}
}
