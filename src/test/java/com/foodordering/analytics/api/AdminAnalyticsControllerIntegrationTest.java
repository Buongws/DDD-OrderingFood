package com.foodordering.analytics.api;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.not;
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
import com.foodordering.customer.infrastructure.persistence.SpringDataCustomerAddressRepository;
import com.foodordering.identity.domain.Role;
import com.foodordering.identity.infrastructure.persistence.SpringDataPasswordResetTokenRepository;
import com.foodordering.identity.infrastructure.persistence.SpringDataRefreshTokenRepository;
import com.foodordering.identity.infrastructure.persistence.SpringDataUserRepository;
import com.foodordering.notification.infrastructure.persistence.SpringDataNotificationRepository;
import com.foodordering.ordering.infrastructure.persistence.SpringDataOrderRepository;
import com.foodordering.payment.infrastructure.persistence.SpringDataPaymentRepository;
import java.math.BigDecimal;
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
class AdminAnalyticsControllerIntegrationTest {

    private static final String CART_PATH = "/api/v1/cart";
    private static final String ORDERS_PATH = "/api/v1/orders";
    private static final String ADMIN_ORDERS_PATH = "/api/v1/admin/orders";
    private static final String ADDRESSES_PATH = "/api/v1/customers/me/addresses";
    private static final String ADMIN_CATEGORIES = "/api/v1/admin/catalog/categories";
    private static final String ADMIN_PRODUCTS = "/api/v1/admin/catalog/products";
    private static final String ADMIN_ANALYTICS = "/api/v1/admin/analytics";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SpringDataPaymentRepository paymentRepository;

    @Autowired
    private SpringDataOrderRepository orderRepository;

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
    private SpringDataNotificationRepository notificationRepository;

    @Autowired
    private SpringDataPasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private SpringDataRefreshTokenRepository refreshTokenRepository;

    @Autowired
    private SpringDataUserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        notificationRepository.deleteAll();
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
    void adminAnalyticsSummarizesPersistedOrdersPaymentsItemsAndCustomers() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");
        String firstCustomerToken = customerAccessToken("first@example.com", "First Customer");
        String secondCustomerToken = customerAccessToken("second@example.com", "Second Customer");
        long categoryId = createCategory(adminToken);
        ProductFixture riceBowl = createProduct(adminToken, categoryId, "Rice Bowl", "50000.00");
        ProductFixture noodleBowl = createProduct(adminToken, categoryId, "Noodle Bowl", "30000.00");
        long firstAddressId = createAddress(firstCustomerToken, "First Customer", "1 First Street");
        long secondAddressId = createAddress(secondCustomerToken, "Second Customer", "2 Second Street");

        long paidOrderId = createOrder(firstCustomerToken, riceBowl, firstAddressId, 2);
        addPersistedDiscount(paidOrderId, "10000.00");
        completeOrder(adminToken, paidOrderId);

        createOrder(secondCustomerToken, noodleBowl, secondAddressId, 1);

        long refundedOrderId = createOrder(firstCustomerToken, noodleBowl, firstAddressId, 1);
        completeOrder(adminToken, refundedOrderId);
        updatePaymentStatus(adminToken, refundedOrderId, "REFUNDED");

        mockMvc.perform(get(ADMIN_ANALYTICS + "/revenue")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paidRevenue").value(144000.00))
                .andExpect(jsonPath("$.data.paidPaymentCount").value(1))
                .andExpect(jsonPath("$.data.pendingPaymentCount").value(1))
                .andExpect(jsonPath("$.data.refundedAmount").value(52000.00))
                .andExpect(jsonPath("$.data.refundedPaymentCount").value(1))
                .andExpect(jsonPath("$.data.orderCount").value(3))
                .andExpect(jsonPath("$.data.discountTotal").value(10000.00));

        mockMvc.perform(get(ADMIN_ANALYTICS + "/orders")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalOrders").value(3))
                .andExpect(jsonPath("$.data.pendingOrders").value(1))
                .andExpect(jsonPath("$.data.completedOrders").value(2))
                .andExpect(jsonPath("$.data.cancelledOrders").value(0));

        mockMvc.perform(get(ADMIN_ANALYTICS + "/best-selling-products")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].productId").value(riceBowl.productId()))
                .andExpect(jsonPath("$.data.items[0].productName").value("Rice Bowl"))
                .andExpect(jsonPath("$.data.items[0].quantitySold").value(2))
                .andExpect(jsonPath("$.data.items[0].salesAmount").value(144000.00))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.size").value(1));

        mockMvc.perform(get(ADMIN_ANALYTICS + "/customers")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCustomers").value(2))
                .andExpect(jsonPath("$.data.recentCustomers").value(2))
                .andExpect(jsonPath("$.data.recentDays").value(30));
    }

    @Test
    void analyticsEndpointsRequireAdmin() throws Exception {
        String customerToken = customerAccessToken("customer@example.com", "Customer User");

        mockMvc.perform(get(ADMIN_ANALYTICS + "/revenue"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get(ADMIN_ANALYTICS + "/revenue")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }

    private void addPersistedDiscount(long orderId, String discountAmount) {
        var order = orderRepository.findById(orderId).orElseThrow();
        order.setCouponId(1L);
        order.setCouponCode("SAVE10");
        order.setDiscountType("FIXED_AMOUNT");
        order.setDiscountValue(new BigDecimal(discountAmount));
        order.setSubtotalBeforeDiscount(order.getTotal().add(new BigDecimal(discountAmount)));
        order.setDiscountAmount(new BigDecimal(discountAmount));
        orderRepository.save(order);
    }

    private void completeOrder(String adminToken, long orderId) throws Exception {
        updateAdminStatus(adminToken, orderId, "CONFIRMED");
        updateAdminStatus(adminToken, orderId, "PREPARING");
        updateAdminStatus(adminToken, orderId, "SHIPPING");
        updateAdminStatus(adminToken, orderId, "COMPLETED");
    }

    private void updateAdminStatus(String accessToken, long orderId, String statusValue) throws Exception {
        mockMvc.perform(patch(ADMIN_ORDERS_PATH + "/" + orderId + "/status")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "%s"
                                }
                                """.formatted(statusValue)))
                .andExpect(status().isOk());
    }

    private void updatePaymentStatus(String accessToken, long orderId, String statusValue) throws Exception {
        mockMvc.perform(patch(ADMIN_ORDERS_PATH + "/" + orderId + "/payment-status")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "%s"
                                }
                                """.formatted(statusValue)))
                .andExpect(status().isOk());
    }

    private long createOrder(String accessToken, ProductFixture product, long addressId, int quantity) throws Exception {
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
                                product.productId(),
                                product.variantId(),
                                product.requiredToppingId(),
                                product.optionalToppingId(),
                                quantity
                        )))
                .andExpect(status().isCreated());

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

    private long createAddress(String accessToken, String recipientName, String streetAddress) throws Exception {
        MvcResult result = mockMvc.perform(post(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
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
                                """.formatted(recipientName, streetAddress)))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
    }

    private long createCategory(String accessToken) throws Exception {
        MvcResult result = mockMvc.perform(post(ADMIN_CATEGORIES)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Meals",
                                  "description": "Lunch menu",
                                  "displayOrder": 1,
                                  "active": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
    }

    private ProductFixture createProduct(String accessToken, long categoryId, String name, String basePrice) throws Exception {
        MvcResult productResult = mockMvc.perform(post(ADMIN_PRODUCTS)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": %d,
                                  "name": "%s",
                                  "description": "%s",
                                  "basePrice": %s,
                                  "available": true
                                }
                                """.formatted(categoryId, name, name + " description", basePrice)))
                .andExpect(status().isCreated())
                .andReturn();
        long productId = responseDataId(productResult);

        long variantId = createVariant(accessToken, productId);
        long requiredToppingId = createTopping(accessToken, productId, "Base choice", "5000.00", true, 1);
        long optionalToppingId = createTopping(accessToken, productId, "Egg", "7000.00", false, 2);
        return new ProductFixture(productId, variantId, requiredToppingId, optionalToppingId);
    }

    private long createVariant(String accessToken, long productId) throws Exception {
        MvcResult result = mockMvc.perform(post(ADMIN_PRODUCTS + "/" + productId + "/variants")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Large",
                                  "additionalPrice": 10000.00,
                                  "available": true,
                                  "displayOrder": 1
                                }
                                """))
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
                                  "available": true,
                                  "displayOrder": %d
                                }
                                """.formatted(name, additionalPrice, required, displayOrder)))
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

    private String customerAccessToken(String email, String fullName) throws Exception {
        registerCustomer(email, "StrongPassword123", fullName);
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

    private record ProductFixture(
            long productId,
            long variantId,
            long requiredToppingId,
            long optionalToppingId
    ) {
    }
}
