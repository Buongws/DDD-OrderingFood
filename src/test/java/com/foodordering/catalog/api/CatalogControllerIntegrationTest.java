package com.foodordering.catalog.api;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodordering.catalog.infrastructure.persistence.SpringDataCategoryRepository;
import com.foodordering.catalog.infrastructure.persistence.SpringDataProductRepository;
import com.foodordering.identity.domain.Role;
import com.foodordering.identity.infrastructure.persistence.SpringDataPasswordResetTokenRepository;
import com.foodordering.identity.infrastructure.persistence.SpringDataRefreshTokenRepository;
import com.foodordering.identity.infrastructure.persistence.SpringDataUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogControllerIntegrationTest {

    private static final String PUBLIC_CATEGORIES = "/api/v1/catalog/categories";
    private static final String PUBLIC_PRODUCTS = "/api/v1/catalog/products";
    private static final String ADMIN_CATEGORIES = "/api/v1/admin/catalog/categories";
    private static final String ADMIN_PRODUCTS = "/api/v1/admin/catalog/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SpringDataProductRepository productRepository;

    @Autowired
    private SpringDataCategoryRepository categoryRepository;

    @Autowired
    private SpringDataPasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private SpringDataRefreshTokenRepository refreshTokenRepository;

    @Autowired
    private SpringDataUserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        passwordResetTokenRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void publicCatalogReadsAreUnauthenticatedAndPaginated() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");
        long drinksId = createCategory(adminToken, "Drinks", "Cold drinks", 2, true);
        createCategory(adminToken, "Food", "Hot meals", 1, true);
        long productId = createProduct(adminToken, drinksId, "Iced Coffee", "Vietnamese coffee", "35000.00", true);

        mockMvc.perform(get(PUBLIC_CATEGORIES + "?page=0&size=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].name").value("Food"))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.first").value(true))
                .andExpect(jsonPath("$.data.last").value(false));

        mockMvc.perform(get(PUBLIC_PRODUCTS + "?page=0&size=200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].id").value(productId))
                .andExpect(jsonPath("$.data.items[0].basePrice").value(35000.00))
                .andExpect(jsonPath("$.data.items[0].currency").value("VND"))
                .andExpect(jsonPath("$.data.size").value(50));

        mockMvc.perform(get(PUBLIC_PRODUCTS + "/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Iced Coffee"))
                .andExpect(jsonPath("$.data.categoryId").value(drinksId));
    }

    @Test
    void adminCatalogManagementRequiresAdminRole() throws Exception {
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String customerToken = loginAccessToken("customer@example.com", "StrongPassword123");

        mockMvc.perform(post(ADMIN_CATEGORIES)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson("Drinks", "Cold drinks", 1, true)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post(ADMIN_CATEGORIES)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson("Drinks", "Cold drinks", 1, true)))
                .andExpect(status().isForbidden());

        String adminToken = adminAccessToken("manager@example.com");
        mockMvc.perform(post(ADMIN_CATEGORIES)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson("Drinks", "Cold drinks", 1, true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Drinks"));
    }

    @Test
    void adminCanCreateUpdateAndDeactivateCategoriesAndProducts() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");
        long categoryId = createCategory(adminToken, "Meals", "Lunch sets", 1, true);
        long productId = createProduct(adminToken, categoryId, "Rice Bowl", "Chicken rice bowl", "65000.00", true);

        mockMvc.perform(put(ADMIN_CATEGORIES + "/" + categoryId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson("Main Meals", "Lunch and dinner", 3, true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Main Meals"))
                .andExpect(jsonPath("$.data.displayOrder").value(3));

        mockMvc.perform(put(ADMIN_PRODUCTS + "/" + productId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(categoryId, "Special Rice Bowl", "Updated bowl", "70000.00", true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Special Rice Bowl"))
                .andExpect(jsonPath("$.data.basePrice").value(70000.00));

        mockMvc.perform(delete(ADMIN_PRODUCTS + "/" + productId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get(PUBLIC_PRODUCTS + "/" + productId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found"));

        mockMvc.perform(get(ADMIN_PRODUCTS + "/" + productId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available").value(false));

        mockMvc.perform(delete(ADMIN_CATEGORIES + "/" + categoryId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get(PUBLIC_CATEGORIES + "/" + categoryId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Category not found"));
    }

    @Test
    void validationAndNotFoundResponsesUseGlobalErrorEnvelope() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");

        mockMvc.perform(post(ADMIN_CATEGORIES)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson("", "Invalid", -1, true)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value(ADMIN_CATEGORIES));

        mockMvc.perform(post(ADMIN_PRODUCTS)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(999L, "Pho", "Soup", "0.00", true)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get(PUBLIC_PRODUCTS + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value(PUBLIC_PRODUCTS + "/999"));
    }

    @Test
    void inactiveCategoriesHidePublicProductsAndRejectNewProducts() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");
        long categoryId = createCategory(adminToken, "Archived", "Old menu", 9, true);
        createProduct(adminToken, categoryId, "Old Tea", "Archived drink", "25000.00", true);

        mockMvc.perform(delete(ADMIN_CATEGORIES + "/" + categoryId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get(PUBLIC_PRODUCTS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(0)));

        mockMvc.perform(post(ADMIN_PRODUCTS)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(categoryId, "New Tea", "Blocked", "30000.00", true)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Product category must be active"));
    }

    private long createCategory(
            String accessToken,
            String name,
            String description,
            int displayOrder,
            boolean active
    ) throws Exception {
        MvcResult result = mockMvc.perform(post(ADMIN_CATEGORIES)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson(name, description, displayOrder, active)))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
    }

    private long createProduct(
            String accessToken,
            long categoryId,
            String name,
            String description,
            String basePrice,
            boolean available
    ) throws Exception {
        MvcResult result = mockMvc.perform(post(ADMIN_PRODUCTS)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(categoryId, name, description, basePrice, available)))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
    }

    private String adminAccessToken(String email) throws Exception {
        registerCustomer(email, "StrongPassword123", "Admin User");
        var user = userRepository.findByEmail(email).orElseThrow();
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        return loginAccessToken(email, "StrongPassword123");
    }

    private void registerCustomer(String email, String password, String fullName) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "%s",
                                  "fullName": "%s"
                                }
                                """.formatted(email, password, fullName)))
                .andExpect(status().isCreated());
    }

    private String loginAccessToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken", not(blankOrNullString())))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("accessToken")
                .asText();
    }

    private long responseDataId(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("id")
                .asLong();
    }

    private String categoryJson(String name, String description, int displayOrder, boolean active) {
        return """
                {
                  "name": "%s",
                  "description": "%s",
                  "displayOrder": %d,
                  "active": %s
                }
                """.formatted(name, description, displayOrder, active);
    }

    private String productJson(long categoryId, String name, String description, String basePrice, boolean available) {
        return """
                {
                  "categoryId": %d,
                  "name": "%s",
                  "description": "%s",
                  "basePrice": %s,
                  "imageUrl": "https://example.com/menu/%s.jpg",
                  "available": %s
                }
                """.formatted(categoryId, name, description, basePrice, name.toLowerCase().replace(" ", "-"), available);
    }
}
