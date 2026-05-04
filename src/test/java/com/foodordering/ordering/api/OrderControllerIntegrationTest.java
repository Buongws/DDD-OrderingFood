package com.foodordering.ordering.api;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodordering.cart.infrastructure.persistence.SpringDataCartRepository;
import com.foodordering.catalog.infrastructure.persistence.SpringDataCategoryRepository;
import com.foodordering.catalog.infrastructure.persistence.SpringDataProductRepository;
import com.foodordering.catalog.infrastructure.persistence.SpringDataProductToppingRepository;
import com.foodordering.catalog.infrastructure.persistence.SpringDataProductVariantRepository;
import com.foodordering.customer.infrastructure.persistence.SpringDataCustomerAddressRepository;
import com.foodordering.identity.domain.Role;
import com.foodordering.identity.infrastructure.persistence.SpringDataPasswordResetTokenRepository;
import com.foodordering.identity.infrastructure.persistence.SpringDataRefreshTokenRepository;
import com.foodordering.identity.infrastructure.persistence.SpringDataUserRepository;
import com.foodordering.ordering.infrastructure.persistence.SpringDataOrderRepository;
import com.foodordering.payment.infrastructure.persistence.SpringDataPaymentRepository;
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
class OrderControllerIntegrationTest {

    private static final String CART_PATH = "/api/v1/cart";
    private static final String ORDERS_PATH = "/api/v1/orders";
    private static final String ADMIN_ORDERS_PATH = "/api/v1/admin/orders";
    private static final String ADDRESSES_PATH = "/api/v1/customers/me/addresses";
    private static final String ADMIN_CATEGORIES = "/api/v1/admin/catalog/categories";
    private static final String ADMIN_PRODUCTS = "/api/v1/admin/catalog/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SpringDataOrderRepository orderRepository;

    @Autowired
    private SpringDataPaymentRepository paymentRepository;

    @Autowired
    private SpringDataCartRepository cartRepository;

    @Autowired
    private SpringDataCustomerAddressRepository addressRepository;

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
        paymentRepository.deleteAll();
        orderRepository.deleteAll();
        cartRepository.deleteAll();
        addressRepository.deleteAll();
        toppingRepository.deleteAll();
        variantRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        passwordResetTokenRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createOrderFromCartSnapshotsCatalogAddressTotalsAndClearsCart() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String token = loginAccessToken("customer@example.com", "StrongPassword123");
        long addressId = createAddress(token, "Customer User", "12 Nguyen Trai");
        addConfiguredCartItem(token, fixture, 2);

        MvcResult orderResult = mockMvc.perform(post(ORDERS_PATH)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "addressId": %d,
                                  "customerNote": "Leave at reception"
                                }
                                """.formatted(addressId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.payment.method").value("COD"))
                .andExpect(jsonPath("$.data.payment.status").value("PENDING"))
                .andExpect(jsonPath("$.data.payment.amount").value(144000.00))
                .andExpect(jsonPath("$.data.address.addressId").value(addressId))
                .andExpect(jsonPath("$.data.address.recipientName").value("Customer User"))
                .andExpect(jsonPath("$.data.address.streetAddress").value("12 Nguyen Trai"))
                .andExpect(jsonPath("$.data.address.latitude").value(10.762622))
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].productId").value(fixture.productId()))
                .andExpect(jsonPath("$.data.items[0].productName").value("Rice Bowl"))
                .andExpect(jsonPath("$.data.items[0].productBasePrice").value(50000.00))
                .andExpect(jsonPath("$.data.items[0].variantId").value(fixture.largeVariantId()))
                .andExpect(jsonPath("$.data.items[0].variantName").value("Large"))
                .andExpect(jsonPath("$.data.items[0].variantAdditionalPrice").value(10000.00))
                .andExpect(jsonPath("$.data.items[0].toppings", hasSize(2)))
                .andExpect(jsonPath("$.data.items[0].toppings[0].toppingName").value("Rice choice"))
                .andExpect(jsonPath("$.data.items[0].toppings[1].toppingName").value("Egg"))
                .andExpect(jsonPath("$.data.items[0].quantity").value(2))
                .andExpect(jsonPath("$.data.items[0].unitPrice").value(72000.00))
                .andExpect(jsonPath("$.data.items[0].subtotal").value(144000.00))
                .andExpect(jsonPath("$.data.total").value(144000.00))
                .andExpect(jsonPath("$.data.currency").value("VND"))
                .andReturn();

        long orderId = responseDataId(orderResult);

        updateCatalogAndAddressAfterOrder(token, fixture, addressId);

        mockMvc.perform(get(ORDERS_PATH + "/" + orderId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.address.recipientName").value("Customer User"))
                .andExpect(jsonPath("$.data.address.streetAddress").value("12 Nguyen Trai"))
                .andExpect(jsonPath("$.data.items[0].productName").value("Rice Bowl"))
                .andExpect(jsonPath("$.data.items[0].variantName").value("Large"))
                .andExpect(jsonPath("$.data.items[0].toppings[1].toppingName").value("Egg"))
                .andExpect(jsonPath("$.data.items[0].unitPrice").value(72000.00))
                .andExpect(jsonPath("$.data.total").value(144000.00))
                .andExpect(jsonPath("$.data.payment.method").value("COD"))
                .andExpect(jsonPath("$.data.payment.status").value("PENDING"))
                .andExpect(jsonPath("$.data.payment.amount").value(144000.00));

        mockMvc.perform(get(CART_PATH)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(0)))
                .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    void createOrderRejectsEmptyCartAndForeignAddress() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("owner@example.com", "StrongPassword123", "Owner User");
        registerCustomer("other@example.com", "StrongPassword123", "Other User");
        String ownerToken = loginAccessToken("owner@example.com", "StrongPassword123");
        String otherToken = loginAccessToken("other@example.com", "StrongPassword123");
        long ownerAddressId = createAddress(ownerToken, "Owner User", "1 Owner Street");

        mockMvc.perform(post(ORDERS_PATH)
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "addressId": %d
                                }
                                """.formatted(ownerAddressId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cart is empty"));

        addConfiguredCartItem(otherToken, fixture, 1);
        mockMvc.perform(post(ORDERS_PATH)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "addressId": %d
                                }
                                """.formatted(ownerAddressId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Address not found"));
    }

    @Test
    void customersCanListAndViewOnlyTheirOwnOrdersWithPaginationMetadata() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("first@example.com", "StrongPassword123", "First User");
        registerCustomer("second@example.com", "StrongPassword123", "Second User");
        String firstToken = loginAccessToken("first@example.com", "StrongPassword123");
        String secondToken = loginAccessToken("second@example.com", "StrongPassword123");
        long firstAddressId = createAddress(firstToken, "First User", "1 First Street");
        long secondAddressId = createAddress(secondToken, "Second User", "2 Second Street");

        long firstOrderId = createOrderWithCart(firstToken, fixture, firstAddressId, 1);
        long secondOrderId = createOrderWithCart(secondToken, fixture, secondAddressId, 1);
        long firstSecondOrderId = createOrderWithCart(firstToken, fixture, firstAddressId, 1);

        mockMvc.perform(get(ORDERS_PATH)
                        .header("Authorization", "Bearer " + firstToken)
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].id").value(firstSecondOrderId))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.first").value(true))
                .andExpect(jsonPath("$.data.last").value(false));

        mockMvc.perform(get(ORDERS_PATH + "/" + secondOrderId)
                        .header("Authorization", "Bearer " + firstToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order not found"));

        mockMvc.perform(get(ORDERS_PATH + "/" + firstOrderId)
                        .header("Authorization", "Bearer " + firstToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(firstOrderId));
    }

    @Test
    void customerCancellationWorksOnlyForPendingOrders() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String customerToken = loginAccessToken("customer@example.com", "StrongPassword123");
        String adminToken = adminAccessToken("manager@example.com");
        long addressId = createAddress(customerToken, "Customer User", "1 Customer Street");
        long pendingOrderId = createOrderWithCart(customerToken, fixture, addressId, 1);

        mockMvc.perform(patch(ORDERS_PATH + "/" + pendingOrderId + "/cancel")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.data.payment.status").value("CANCELLED"));

        long confirmedOrderId = createOrderWithCart(customerToken, fixture, addressId, 1);
        updateAdminStatus(adminToken, confirmedOrderId, "CONFIRMED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));

        mockMvc.perform(patch(ORDERS_PATH + "/" + confirmedOrderId + "/cancel")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Only pending orders can be cancelled by customers"));
    }

    @Test
    void adminOrderEndpointsRequireAdminAndEnforceStatusTransitions() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String customerToken = loginAccessToken("customer@example.com", "StrongPassword123");
        String adminToken = adminAccessToken("admin@example.com");
        long addressId = createAddress(customerToken, "Customer User", "1 Customer Street");
        long orderId = createOrderWithCart(customerToken, fixture, addressId, 1);

        mockMvc.perform(get(ADMIN_ORDERS_PATH)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        updateAdminStatus(customerToken, orderId, "CONFIRMED")
                .andExpect(status().isForbidden());

        updateAdminStatus(adminToken, orderId, "PREPARING")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Order status transition is not allowed"));

        updateAdminStatus(adminToken, orderId, "CONFIRMED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));
        updateAdminStatus(adminToken, orderId, "PREPARING").andExpect(status().isOk());
        updateAdminStatus(adminToken, orderId, "SHIPPING").andExpect(status().isOk());
        updateAdminStatus(adminToken, orderId, "COMPLETED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.payment.status").value("PAID"));

        updateAdminStatus(adminToken, orderId, "CANCELLED")
                .andExpect(status().isBadRequest());

        mockMvc.perform(get(ADMIN_ORDERS_PATH)
                        .header("Authorization", "Bearer " + adminToken)
                        .param("page", "0")
                        .param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].id").value(orderId))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.size").value(50));
    }

    @Test
    void adminCanUpdatePaymentStatusAndCustomerCannot() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String customerToken = loginAccessToken("customer@example.com", "StrongPassword123");
        String adminToken = adminAccessToken("admin@example.com");
        long addressId = createAddress(customerToken, "Customer User", "1 Customer Street");
        long orderId = createOrderWithCart(customerToken, fixture, addressId, 1);

        updatePaymentStatus(customerToken, orderId, "PAID")
                .andExpect(status().isForbidden());

        updatePaymentStatus(adminToken, orderId, "PAID")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(orderId))
                .andExpect(jsonPath("$.data.payment.method").value("COD"))
                .andExpect(jsonPath("$.data.payment.status").value("PAID"))
                .andExpect(jsonPath("$.data.payment.amount").value(72000.00));

        updatePaymentStatus(adminToken, orderId, "FAILED")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Payment status transition is not allowed"));
    }

    @Test
    void adminOrderCancellationCancelsPendingPayment() throws Exception {
        CatalogFixture fixture = createCatalogFixture();
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String customerToken = loginAccessToken("customer@example.com", "StrongPassword123");
        String adminToken = adminAccessToken("admin@example.com");
        long addressId = createAddress(customerToken, "Customer User", "1 Customer Street");
        long orderId = createOrderWithCart(customerToken, fixture, addressId, 1);

        updateAdminStatus(adminToken, orderId, "CANCELLED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.data.payment.status").value("CANCELLED"));
    }

    private ResultActionsWithStatus updateAdminStatus(String accessToken, long orderId, String status) {
        return new ResultActionsWithStatus(() -> mockMvc.perform(patch(ADMIN_ORDERS_PATH + "/" + orderId + "/status")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "status": "%s"
                        }
                        """.formatted(status))));
    }

    private ResultActionsWithStatus updatePaymentStatus(String accessToken, long orderId, String status) {
        return new ResultActionsWithStatus(() -> mockMvc.perform(patch(ADMIN_ORDERS_PATH + "/" + orderId + "/payment-status")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "status": "%s"
                        }
                        """.formatted(status))));
    }

    private long createOrderWithCart(String accessToken, CatalogFixture fixture, long addressId, int quantity) throws Exception {
        addConfiguredCartItem(accessToken, fixture, quantity);
        MvcResult result = mockMvc.perform(post(ORDERS_PATH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "addressId": %d
                                }
                                """.formatted(addressId)))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
    }

    private void addConfiguredCartItem(String accessToken, CatalogFixture fixture, int quantity) throws Exception {
        mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": %d,
                                  "variantId": %d,
                                  "toppingIds": [%d, %d],
                                  "quantity": %d
                                }
                                """.formatted(
                                fixture.productId(),
                                fixture.largeVariantId(),
                                fixture.requiredToppingId(),
                                fixture.optionalToppingId(),
                                quantity
                        )))
                .andExpect(status().isCreated());
    }

    private void updateCatalogAndAddressAfterOrder(String accessToken, CatalogFixture fixture, long addressId) throws Exception {
        mockMvc.perform(put(ADMIN_PRODUCTS + "/" + fixture.productId())
                        .header("Authorization", "Bearer " + fixture.adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": %d,
                                  "name": "Changed Rice Bowl",
                                  "description": "Changed",
                                  "basePrice": 90000.00,
                                  "available": true
                                }
                                """.formatted(fixture.categoryId())))
                .andExpect(status().isOk());

        mockMvc.perform(put(ADMIN_PRODUCTS + "/" + fixture.productId() + "/variants/" + fixture.largeVariantId())
                        .header("Authorization", "Bearer " + fixture.adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Changed Large",
                                  "additionalPrice": 30000.00,
                                  "available": true,
                                  "displayOrder": 1
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put(ADMIN_PRODUCTS + "/" + fixture.productId() + "/toppings/" + fixture.optionalToppingId())
                        .header("Authorization", "Bearer " + fixture.adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Changed Egg",
                                  "additionalPrice": 20000.00,
                                  "required": false,
                                  "available": true,
                                  "displayOrder": 2
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put(ADDRESSES_PATH + "/" + addressId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson("Changed Recipient", "99 Changed Street")))
                .andExpect(status().isOk());
    }

    private CatalogFixture createCatalogFixture() throws Exception {
        String adminToken = adminAccessToken("fixture-admin@example.com");
        long categoryId = createCategory(adminToken, "Meals", "Lunch menu", 1, true);
        long productId = createProduct(adminToken, categoryId, "Rice Bowl", "Chicken rice bowl", "50000.00", true);
        long largeVariantId = createVariant(adminToken, productId, "Large", "10000.00", true, 1);
        long requiredToppingId = createTopping(adminToken, productId, "Rice choice", "5000.00", true, true, 1);
        long optionalToppingId = createTopping(adminToken, productId, "Egg", "7000.00", false, true, 2);
        return new CatalogFixture(categoryId, productId, largeVariantId, requiredToppingId, optionalToppingId, adminToken);
    }

    private long createAddress(String accessToken, String recipientName, String streetAddress) throws Exception {
        MvcResult result = mockMvc.perform(post(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(recipientName, streetAddress)))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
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

    private String addressJson(String recipientName, String streetAddress) {
        return """
                {
                  "recipientName": "%s",
                  "phoneNumber": "0900000000",
                  "streetAddress": "%s",
                  "ward": "Ward 1",
                  "district": "District 1",
                  "city": "Ho Chi Minh City",
                  "latitude": 10.762622,
                  "longitude": 106.660172
                }
                """.formatted(recipientName, streetAddress);
    }

    private record CatalogFixture(
            long categoryId,
            long productId,
            long largeVariantId,
            long requiredToppingId,
            long optionalToppingId,
            String adminToken
    ) {
    }

    @FunctionalInterface
    private interface ResultActionsFactory {
        org.springframework.test.web.servlet.ResultActions perform() throws Exception;
    }

    private record ResultActionsWithStatus(ResultActionsFactory factory) {

        org.springframework.test.web.servlet.ResultActions andExpect(org.springframework.test.web.servlet.ResultMatcher matcher)
                throws Exception {
            return factory.perform().andExpect(matcher);
        }
    }
}
