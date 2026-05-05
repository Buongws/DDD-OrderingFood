package com.foodordering.review.api;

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
class ProductReviewControllerIntegrationTest {

    private static final String CART_PATH = "/api/v1/cart";
    private static final String ORDERS_PATH = "/api/v1/orders";
    private static final String ADMIN_ORDERS_PATH = "/api/v1/admin/orders";
    private static final String ADDRESSES_PATH = "/api/v1/customers/me/addresses";
    private static final String ADMIN_CATEGORIES = "/api/v1/admin/catalog/categories";
    private static final String ADMIN_PRODUCTS = "/api/v1/admin/catalog/products";
    private static final String PUBLIC_PRODUCTS = "/api/v1/catalog/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
    void customerWithCompletedPurchaseCanCreateReviewAndCatalogExposesRatings() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String customerToken = customerAccessToken("customer@example.com", "Customer User");
        long orderId = createOrder(customerToken, productId);
        completeOrder(adminToken, orderId);

        mockMvc.perform(post(reviewsPath(productId))
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rating": 5,
                                  "comment": "Excellent lunch"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.productId").value(productId))
                .andExpect(jsonPath("$.data.reviewerName").value("Customer User"))
                .andExpect(jsonPath("$.data.rating").value(5))
                .andExpect(jsonPath("$.data.comment").value("Excellent lunch"));

        mockMvc.perform(get(PUBLIC_PRODUCTS)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].averageRating").value(5.0))
                .andExpect(jsonPath("$.data.items[0].reviewCount").value(1));

        mockMvc.perform(get(PUBLIC_PRODUCTS + "/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.averageRating").value(5.0))
                .andExpect(jsonPath("$.data.reviewCount").value(1));
    }

    @Test
    void customerWithoutCompletedPurchaseCannotCreateReview() throws Exception {
        long productId = createCatalogProduct();
        String customerToken = customerAccessToken("customer@example.com", "Customer User");

        mockMvc.perform(post(reviewsPath(productId))
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(4, "Looks good")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Only completed purchases can be reviewed"));
    }

    @Test
    void pendingAndCancelledOrdersDoNotAllowReviews() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String pendingToken = customerAccessToken("pending@example.com", "Pending User");
        String cancelledToken = customerAccessToken("cancelled@example.com", "Cancelled User");

        createOrder(pendingToken, productId);
        long cancelledOrderId = createOrder(cancelledToken, productId);
        updateAdminStatus(adminToken, cancelledOrderId, "CANCELLED").andExpect(status().isOk());

        mockMvc.perform(post(reviewsPath(productId))
                        .header("Authorization", "Bearer " + pendingToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(4, "Pending order")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Only completed purchases can be reviewed"));

        mockMvc.perform(post(reviewsPath(productId))
                        .header("Authorization", "Bearer " + cancelledToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(4, "Cancelled order")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Only completed purchases can be reviewed"));
    }

    @Test
    void ratingOutsideBoundsIsRejected() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String customerToken = customerAccessToken("customer@example.com", "Customer User");
        completeOrder(adminToken, createOrder(customerToken, productId));

        mockMvc.perform(post(reviewsPath(productId))
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(0, "Too low")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post(reviewsPath(productId))
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(6, "Too high")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateReviewIsRejectedAndAverageUpdatesAcrossCustomers() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String firstToken = customerAccessToken("first@example.com", "First User");
        String secondToken = customerAccessToken("second@example.com", "Second User");
        completeOrder(adminToken, createOrder(firstToken, productId));
        completeOrder(adminToken, createOrder(secondToken, productId));

        createReview(firstToken, productId, 5, "Great");
        createReview(secondToken, productId, 3, "Fine");

        mockMvc.perform(post(reviewsPath(productId))
                        .header("Authorization", "Bearer " + firstToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(4, "Second attempt")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Product has already been reviewed by this customer"));

        mockMvc.perform(get(PUBLIC_PRODUCTS + "/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.averageRating").value(4.0))
                .andExpect(jsonPath("$.data.reviewCount").value(2));
    }

    @Test
    void publicReviewListingIsPaginatedAndDeterministic() throws Exception {
        long productId = createCatalogProduct();
        String adminToken = adminAccessToken("admin@example.com");
        String firstToken = customerAccessToken("first@example.com", "First User");
        String secondToken = customerAccessToken("second@example.com", "Second User");
        completeOrder(adminToken, createOrder(firstToken, productId));
        completeOrder(adminToken, createOrder(secondToken, productId));

        long firstReviewId = createReview(firstToken, productId, 5, "First review");
        long secondReviewId = createReview(secondToken, productId, 4, "Second review");

        mockMvc.perform(get(reviewsPath(productId))
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].id").value(secondReviewId))
                .andExpect(jsonPath("$.data.items[0].comment").value("Second review"))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.first").value(true))
                .andExpect(jsonPath("$.data.last").value(false));

        mockMvc.perform(get(reviewsPath(productId))
                        .param("page", "1")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].id").value(firstReviewId))
                .andExpect(jsonPath("$.data.items[0].comment").value("First review"));
    }

    private long createReview(String accessToken, long productId, int rating, String comment) throws Exception {
        MvcResult result = mockMvc.perform(post(reviewsPath(productId))
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(rating, comment)))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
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

    private void completeOrder(String adminToken, long orderId) throws Exception {
        updateAdminStatus(adminToken, orderId, "CONFIRMED").andExpect(status().isOk());
        updateAdminStatus(adminToken, orderId, "PREPARING").andExpect(status().isOk());
        updateAdminStatus(adminToken, orderId, "SHIPPING").andExpect(status().isOk());
        updateAdminStatus(adminToken, orderId, "COMPLETED").andExpect(status().isOk());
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

    private String reviewsPath(long productId) {
        return "/api/v1/products/" + productId + "/reviews";
    }

    private String reviewJson(int rating, String comment) {
        return """
                {
                  "rating": %d,
                  "comment": "%s"
                }
                """.formatted(rating, comment);
    }
}
