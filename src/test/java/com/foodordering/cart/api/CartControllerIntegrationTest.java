package com.foodordering.cart.api;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodordering.cart.infrastructure.persistence.SpringDataCartRepository;
import com.foodordering.catalog.infrastructure.persistence.SpringDataCategoryRepository;
import com.foodordering.catalog.infrastructure.persistence.SpringDataProductRepository;
import com.foodordering.catalog.infrastructure.persistence.SpringDataProductToppingRepository;
import com.foodordering.catalog.infrastructure.persistence.SpringDataProductVariantRepository;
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
class CartControllerIntegrationTest {

    private static final String CART_PATH = "/api/v1/cart";
    private static final String ADMIN_CATEGORIES = "/api/v1/admin/catalog/categories";
    private static final String ADMIN_PRODUCTS = "/api/v1/admin/catalog/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SpringDataCartRepository cartRepository;

    @Autowired
    private SpringDataProductToppingRepository toppingRepository;

    @Autowired
    private SpringDataProductVariantRepository variantRepository;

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
        cartRepository.deleteAll();
        toppingRepository.deleteAll();
        variantRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        passwordResetTokenRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void cartEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get(CART_PATH))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(post(CART_PATH + "/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": 1,
                                  "quantity": 1
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedCustomerCanAddConfiguredItemAndSeeCurrentTotals() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String token = loginAccessToken("customer@example.com", "StrongPassword123");

        MvcResult addResult = mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemJson(
                                fixture.productId(),
                                fixture.largeVariantId(),
                                fixture.requiredToppingId(),
                                fixture.optionalToppingId(),
                                2
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].productId").value(fixture.productId()))
                .andExpect(jsonPath("$.data.items[0].productName").value("Rice Bowl"))
                .andExpect(jsonPath("$.data.items[0].variantId").value(fixture.largeVariantId()))
                .andExpect(jsonPath("$.data.items[0].variantName").value("Large"))
                .andExpect(jsonPath("$.data.items[0].toppings", hasSize(2)))
                .andExpect(jsonPath("$.data.items[0].quantity").value(2))
                .andExpect(jsonPath("$.data.items[0].unitPrice").value(72000.00))
                .andExpect(jsonPath("$.data.items[0].subtotal").value(144000.00))
                .andExpect(jsonPath("$.data.total").value(144000.00))
                .andExpect(jsonPath("$.data.currency").value("VND"))
                .andReturn();

        long itemId = responseItemId(addResult);

        mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemJson(
                                fixture.productId(),
                                fixture.largeVariantId(),
                                fixture.optionalToppingId(),
                                fixture.requiredToppingId(),
                                1
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].id").value(itemId))
                .andExpect(jsonPath("$.data.items[0].quantity").value(3))
                .andExpect(jsonPath("$.data.total").value(216000.00));

        mockMvc.perform(get(CART_PATH)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].id").value(itemId))
                .andExpect(jsonPath("$.data.items[0].quantity").value(3))
                .andExpect(jsonPath("$.data.total").value(216000.00));
    }

    @Test
    void updatingQuantityAndRemovingItemRecalculateCartTotal() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String token = loginAccessToken("customer@example.com", "StrongPassword123");
        long itemId = addConfiguredItem(token, fixture, 2);

        mockMvc.perform(patch(CART_PATH + "/items/" + itemId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "quantity": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].quantity").value(1))
                .andExpect(jsonPath("$.data.items[0].subtotal").value(72000.00))
                .andExpect(jsonPath("$.data.total").value(72000.00));

        mockMvc.perform(patch(CART_PATH + "/items/" + itemId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "quantity": 0
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete(CART_PATH + "/items/" + itemId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(0)))
                .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    void customerCannotMutateAnotherCustomersCartItem() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("owner@example.com", "StrongPassword123", "Owner User");
        registerCustomer("other@example.com", "StrongPassword123", "Other User");
        String ownerToken = loginAccessToken("owner@example.com", "StrongPassword123");
        String otherToken = loginAccessToken("other@example.com", "StrongPassword123");
        long ownerItemId = addConfiguredItem(ownerToken, fixture, 1);

        mockMvc.perform(patch(CART_PATH + "/items/" + ownerItemId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "quantity": 2
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cart item not found"));

        mockMvc.perform(delete(CART_PATH + "/items/" + ownerItemId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(get(CART_PATH)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].id").value(ownerItemId));
    }

    @Test
    void invalidProductVariantAndToppingSelectionsAreRejected() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String token = loginAccessToken("customer@example.com", "StrongPassword123");

        mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": 999999,
                                  "quantity": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found"));

        mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemJson(
                                fixture.productId(),
                                fixture.otherProductVariantId(),
                                fixture.requiredToppingId(),
                                fixture.optionalToppingId(),
                                1
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Product variant is not available for this product"));

        mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemJson(
                                fixture.productId(),
                                fixture.unavailableVariantId(),
                                fixture.requiredToppingId(),
                                fixture.optionalToppingId(),
                                1
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Product variant is not available"));

        mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": %d,
                                  "variantId": %d,
                                  "toppingIds": [%d],
                                  "quantity": 1
                                }
                                """.formatted(fixture.productId(), fixture.largeVariantId(), fixture.optionalToppingId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Required product toppings must be selected"));

        mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemJson(
                                fixture.productId(),
                                fixture.largeVariantId(),
                                fixture.requiredToppingId(),
                                fixture.unavailableToppingId(),
                                1
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Product topping is not available for this product"));

        mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemJson(
                                fixture.productId(),
                                fixture.largeVariantId(),
                                fixture.requiredToppingId(),
                                fixture.otherProductToppingId(),
                                1
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Product topping is not available for this product"));
    }

    private long addConfiguredItem(String accessToken, CatalogFixture fixture, int quantity) throws Exception {
        MvcResult result = mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemJson(
                                fixture.productId(),
                                fixture.largeVariantId(),
                                fixture.requiredToppingId(),
                                fixture.optionalToppingId(),
                                quantity
                        )))
                .andExpect(status().isCreated())
                .andReturn();
        return responseItemId(result);
    }

    private CatalogFixture createCatalogFixture() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");
        long categoryId = createCategory(adminToken, "Meals", "Lunch menu", 1, true);
        long productId = createProduct(adminToken, categoryId, "Rice Bowl", "Chicken rice bowl", "50000.00", true);
        long largeVariantId = createVariant(adminToken, productId, "Large", "10000.00", true, 1);
        long unavailableVariantId = createVariant(adminToken, productId, "Hidden", "20000.00", false, 2);
        long requiredToppingId = createTopping(adminToken, productId, "Rice choice", "5000.00", true, true, 1);
        long optionalToppingId = createTopping(adminToken, productId, "Egg", "7000.00", false, true, 2);
        long unavailableToppingId = createTopping(adminToken, productId, "Archived sauce", "3000.00", false, false, 3);

        long otherProductId = createProduct(adminToken, categoryId, "Noodle Bowl", "Noodles", "45000.00", true);
        long otherProductVariantId = createVariant(adminToken, otherProductId, "Large", "10000.00", true, 1);
        long otherProductToppingId = createTopping(adminToken, otherProductId, "Noodle topping", "5000.00", false, true, 1);
        return new CatalogFixture(
                productId,
                largeVariantId,
                unavailableVariantId,
                requiredToppingId,
                optionalToppingId,
                unavailableToppingId,
                otherProductVariantId,
                otherProductToppingId
        );
    }

    private long createCategory(String accessToken, String name, String description, int displayOrder, boolean active) throws Exception {
        MvcResult result = mockMvc.perform(post(ADMIN_CATEGORIES)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "description": "%s",
                                  "displayOrder": %d,
                                  "active": %s
                                }
                                """.formatted(name, description, displayOrder, active)))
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
                        .content("""
                                {
                                  "categoryId": %d,
                                  "name": "%s",
                                  "description": "%s",
                                  "basePrice": %s,
                                  "available": %s
                                }
                                """.formatted(categoryId, name, description, basePrice, available)))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
    }

    private long createVariant(
            String accessToken,
            long productId,
            String name,
            String additionalPrice,
            boolean available,
            int displayOrder
    ) throws Exception {
        MvcResult result = mockMvc.perform(post(ADMIN_PRODUCTS + "/" + productId + "/variants")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "additionalPrice": %s,
                                  "available": %s,
                                  "displayOrder": %d
                                }
                                """.formatted(name, additionalPrice, available, displayOrder)))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
    }

    private long createTopping(
            String accessToken,
            long productId,
            String name,
            String additionalPrice,
            boolean required,
            boolean available,
            int displayOrder
    ) throws Exception {
        MvcResult result = mockMvc.perform(post(ADMIN_PRODUCTS + "/" + productId + "/toppings")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "additionalPrice": %s,
                                  "required": %s,
                                  "available": %s,
                                  "displayOrder": %d
                                }
                                """.formatted(name, additionalPrice, required, available, displayOrder)))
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

    private long responseItemId(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("items")
                .path(0)
                .path("id")
                .asLong();
    }

    private String addItemJson(long productId, long variantId, long firstToppingId, long secondToppingId, int quantity) {
        return """
                {
                  "productId": %d,
                  "variantId": %d,
                  "toppingIds": [%d, %d],
                  "quantity": %d
                }
                """.formatted(productId, variantId, firstToppingId, secondToppingId, quantity);
    }

    private record CatalogFixture(
            long productId,
            long largeVariantId,
            long unavailableVariantId,
            long requiredToppingId,
            long optionalToppingId,
            long unavailableToppingId,
            long otherProductVariantId,
            long otherProductToppingId
    ) {
    }
}
