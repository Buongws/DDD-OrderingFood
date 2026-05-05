package com.foodordering.notification.api;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.hasSize;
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
import com.foodordering.review.infrastructure.persistence.SpringDataProductReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificationControllerIntegrationTest {

    private static final String NOTIFICATIONS_PATH = "/api/v1/notifications";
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
    private SpringDataNotificationRepository notificationRepository;

    @Autowired
    private SpringDataProductReviewRepository reviewRepository;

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
    private SpringDataPasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private SpringDataRefreshTokenRepository refreshTokenRepository;

    @Autowired
    private SpringDataUserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        notificationRepository.deleteAll();
        reviewRepository.deleteAll();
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
    void authenticatedUserCanListOwnNotificationsWithPaginationMetadata() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String customerToken = customerAccessToken("customer@example.com", "Customer User");
        long orderId = createOrder(customerToken, productId);

        updateAdminStatus(adminToken, orderId, "CONFIRMED").andExpect(status().isOk());
        updateAdminStatus(adminToken, orderId, "PREPARING").andExpect(status().isOk());

        mockMvc.perform(get(NOTIFICATIONS_PATH)
                        .header("Authorization", "Bearer " + customerToken)
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].type").value("ORDER_STATUS_UPDATED"))
                .andExpect(jsonPath("$.data.items[0].referenceType").value("ORDER"))
                .andExpect(jsonPath("$.data.items[0].referenceId").value(orderId))
                .andExpect(jsonPath("$.data.items[0].read").value(false))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.first").value(true))
                .andExpect(jsonPath("$.data.last").value(false));
    }

    @Test
    void userCannotAccessAnotherUsersNotification() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String ownerToken = customerAccessToken("owner@example.com", "Owner User");
        String otherToken = customerAccessToken("other@example.com", "Other User");
        long orderId = createOrder(ownerToken, productId);
        updateAdminStatus(adminToken, orderId, "CONFIRMED").andExpect(status().isOk());
        long notificationId = firstNotificationId(ownerToken);

        mockMvc.perform(patch(NOTIFICATIONS_PATH + "/" + notificationId + "/read")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Notification not found"));

        mockMvc.perform(get(NOTIFICATIONS_PATH)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(0)));
    }

    @Test
    void markingOneNotificationAsReadPersistsReadStateAndTimestamp() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String customerToken = customerAccessToken("customer@example.com", "Customer User");
        long orderId = createOrder(customerToken, productId);
        updateAdminStatus(adminToken, orderId, "CONFIRMED").andExpect(status().isOk());
        long notificationId = firstNotificationId(customerToken);

        mockMvc.perform(patch(NOTIFICATIONS_PATH + "/" + notificationId + "/read")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(notificationId))
                .andExpect(jsonPath("$.data.read").value(true))
                .andExpect(jsonPath("$.data.readAt", not(blankOrNullString())));

        mockMvc.perform(get(NOTIFICATIONS_PATH)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].id").value(notificationId))
                .andExpect(jsonPath("$.data.items[0].read").value(true))
                .andExpect(jsonPath("$.data.items[0].readAt", not(blankOrNullString())));
    }

    @Test
    void markAllReadMarksEveryUnreadNotificationForCurrentUser() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String customerToken = customerAccessToken("customer@example.com", "Customer User");
        long orderId = createOrder(customerToken, productId);
        updateAdminStatus(adminToken, orderId, "CONFIRMED").andExpect(status().isOk());
        updateAdminStatus(adminToken, orderId, "PREPARING").andExpect(status().isOk());

        mockMvc.perform(patch(NOTIFICATIONS_PATH + "/read-all")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updatedCount").value(2));

        mockMvc.perform(get(NOTIFICATIONS_PATH)
                        .header("Authorization", "Bearer " + customerToken)
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(2)))
                .andExpect(jsonPath("$.data.items[0].read").value(true))
                .andExpect(jsonPath("$.data.items[0].readAt", not(blankOrNullString())))
                .andExpect(jsonPath("$.data.items[1].read").value(true))
                .andExpect(jsonPath("$.data.items[1].readAt", not(blankOrNullString())));
    }

    @Test
    void orderStatusUpdateAndCancellationCreateNotifications() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String customerToken = customerAccessToken("customer@example.com", "Customer User");
        long statusOrderId = createOrder(customerToken, productId);
        long customerCancelledOrderId = createOrder(customerToken, productId);
        long adminCancelledOrderId = createOrder(customerToken, productId);

        updateAdminStatus(adminToken, statusOrderId, "CONFIRMED").andExpect(status().isOk());
        mockMvc.perform(patch(ORDERS_PATH + "/" + customerCancelledOrderId + "/cancel")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk());
        updateAdminStatus(adminToken, adminCancelledOrderId, "CANCELLED").andExpect(status().isOk());

        mockMvc.perform(get(NOTIFICATIONS_PATH)
                        .header("Authorization", "Bearer " + customerToken)
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(3)))
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.items[0].type").value("ORDER_CANCELLED"))
                .andExpect(jsonPath("$.data.items[1].type").value("ORDER_CANCELLED"))
                .andExpect(jsonPath("$.data.items[2].type").value("ORDER_STATUS_UPDATED"));
    }

    @Test
    void notificationEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get(NOTIFICATIONS_PATH))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch(NOTIFICATIONS_PATH + "/1/read"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch(NOTIFICATIONS_PATH + "/read-all"))
                .andExpect(status().isUnauthorized());
    }

    private long firstNotificationId(String accessToken) throws Exception {
        MvcResult result = mockMvc.perform(get(NOTIFICATIONS_PATH)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("items")
                .get(0)
                .path("id")
                .asLong();
    }

    private long createOrder(String accessToken, long productId) throws Exception {
        long addressId = createAddress(accessToken);
        mockMvc.perform(post(CART_PATH + "/items")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productId": %d,
                                  "quantity": 1
                                }
                                """.formatted(productId)))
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

    private ResultActions updateAdminStatus(String accessToken, long orderId, String statusValue) throws Exception {
        return mockMvc.perform(patch(ADMIN_ORDERS_PATH + "/" + orderId + "/status")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "status": "%s"
                        }
                        """.formatted(statusValue)));
    }

    private long createCatalogProduct() throws Exception {
        String adminToken = adminAccessToken("catalog-admin@example.com");
        long categoryId = createCategory(adminToken);
        return createProduct(adminToken, categoryId);
    }

    private long createAddress(String accessToken) throws Exception {
        MvcResult result = mockMvc.perform(post(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "recipientName": "Customer User",
                                  "phoneNumber": "0900000000",
                                  "streetAddress": "12 Nguyen Trai",
                                  "ward": "Ward 1",
                                  "district": "District 1",
                                  "city": "Ho Chi Minh City",
                                  "latitude": 10.762622,
                                  "longitude": 106.660172
                                }
                                """))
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

    private long createProduct(String accessToken, long categoryId) throws Exception {
        MvcResult result = mockMvc.perform(post(ADMIN_PRODUCTS)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": %d,
                                  "name": "Rice Bowl",
                                  "description": "Chicken rice bowl",
                                  "basePrice": 50000.00,
                                  "available": true
                                }
                                """.formatted(categoryId)))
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
}
