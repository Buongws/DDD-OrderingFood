package com.foodordering.promotion.api;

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
import com.foodordering.promotion.infrastructure.persistence.SpringDataCouponRepository;
import com.foodordering.promotion.infrastructure.persistence.SpringDataCouponUsageRepository;
import java.time.Instant;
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
class PromotionControllerIntegrationTest {

    private static final String CART_PATH = "/api/v1/cart";
    private static final String ORDERS_PATH = "/api/v1/orders";
    private static final String COUPONS_PATH = "/api/v1/coupons";
    private static final String ADMIN_COUPONS_PATH = "/api/v1/admin/coupons";
    private static final String ADDRESSES_PATH = "/api/v1/customers/me/addresses";
    private static final String ADMIN_CATEGORIES = "/api/v1/admin/catalog/categories";
    private static final String ADMIN_PRODUCTS = "/api/v1/admin/catalog/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SpringDataCouponUsageRepository couponUsageRepository;

    @Autowired
    private SpringDataCouponRepository couponRepository;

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
        couponUsageRepository.deleteAll();
        paymentRepository.deleteAll();
        orderRepository.deleteAll();
        cartRepository.deleteAll();
        addressRepository.deleteAll();
        toppingRepository.deleteAll();
        variantRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        couponRepository.deleteAll();
        passwordResetTokenRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void adminCanManageCouponsAndCustomerCannotAccessAdminCouponApis() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String customerToken = loginAccessToken("customer@example.com", "StrongPassword123");

        mockMvc.perform(post(ADMIN_COUPONS_PATH)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(couponJson("SAVE10", "PERCENTAGE", "10.00", null, "15000.00", null, null, null, null, true)))
                .andExpect(status().isForbidden());

        long couponId = createCoupon(adminToken, "SAVE10", "PERCENTAGE", "10.00", "100000.00", "15000.00", 100, 2, true);

        mockMvc.perform(get(ADMIN_COUPONS_PATH + "/" + couponId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("SAVE10"))
                .andExpect(jsonPath("$.data.discountType").value("PERCENTAGE"))
                .andExpect(jsonPath("$.data.maximumDiscountAmount").value(15000.00));

        mockMvc.perform(get(ADMIN_COUPONS_PATH)
                        .header("Authorization", "Bearer " + adminToken)
                        .param("page", "0")
                        .param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mockMvc.perform(put(ADMIN_COUPONS_PATH + "/" + couponId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(couponJson("SAVE15", "PERCENTAGE", "15.00", "100000.00", "20000.00", 100, 2, null, null, true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("SAVE15"))
                .andExpect(jsonPath("$.data.discountValue").value(15.00));

        mockMvc.perform(post(ADMIN_COUPONS_PATH)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(couponJson("save15", "FIXED_AMOUNT", "1000.00", null, null, null, null, null, null, true)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Coupon code already exists: save15"));

        mockMvc.perform(delete(ADMIN_COUPONS_PATH + "/" + couponId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get(ADMIN_COUPONS_PATH + "/" + couponId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));
    }

    @Test
    void customerCanValidateEligibleCouponAndIneligibleCouponsAreRejected() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");
        CatalogFixture fixture = createCatalogFixture(adminToken);
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String customerToken = loginAccessToken("customer@example.com", "StrongPassword123");
        addConfiguredCartItem(customerToken, fixture, 2);

        createCoupon(adminToken, "SAVE10", "PERCENTAGE", "10.00", "100000.00", "10000.00", null, null, true);
        validateCoupon(customerToken, "save10")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.subtotal").value(144000.00))
                .andExpect(jsonPath("$.data.discountAmount").value(10000.00))
                .andExpect(jsonPath("$.data.finalTotal").value(134000.00))
                .andExpect(jsonPath("$.data.coupon.code").value("SAVE10"));

        createCoupon(adminToken, "FIXED", "FIXED_AMOUNT", "200000.00", null, null, null, null, true);
        validateCoupon(customerToken, "FIXED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.discountAmount").value(144000.00))
                .andExpect(jsonPath("$.data.finalTotal").value(0.00));

        createCoupon(adminToken, "INACTIVE", "PERCENTAGE", "10.00", null, null, null, null, false);
        validateCoupon(customerToken, "INACTIVE")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Coupon is inactive"));

        createCoupon(adminToken, "FUTURE", "PERCENTAGE", "10.00", null, null, null, null, Instant.now().plusSeconds(3600), null, true);
        validateCoupon(customerToken, "FUTURE")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Coupon is not active yet"));

        createCoupon(adminToken, "EXPIRED", "PERCENTAGE", "10.00", null, null, null, null, null, Instant.now().minusSeconds(3600), true);
        validateCoupon(customerToken, "EXPIRED")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Coupon is expired"));

        createCoupon(adminToken, "MINIMUM", "PERCENTAGE", "10.00", "200000.00", null, null, null, true);
        validateCoupon(customerToken, "MINIMUM")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Order subtotal is below coupon minimum"));
    }

    @Test
    void creatingOrderWithCouponAppliesDiscountRecordsUsageAndUsesDiscountedPaymentAmount() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");
        CatalogFixture fixture = createCatalogFixture(adminToken);
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String customerToken = loginAccessToken("customer@example.com", "StrongPassword123");
        long addressId = createAddress(customerToken, "Customer User", "12 Nguyen Trai");
        createCoupon(adminToken, "ORDER10", "PERCENTAGE", "10.00", null, "10000.00", 1, 1, true);
        addConfiguredCartItem(customerToken, fixture, 2);

        MvcResult orderResult = mockMvc.perform(post(ORDERS_PATH)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "addressId": %d,
                                  "couponCode": "order10"
                                }
                                """.formatted(addressId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.subtotalBeforeDiscount").value(144000.00))
                .andExpect(jsonPath("$.data.discountAmount").value(10000.00))
                .andExpect(jsonPath("$.data.finalTotal").value(134000.00))
                .andExpect(jsonPath("$.data.total").value(134000.00))
                .andExpect(jsonPath("$.data.couponCode").value("ORDER10"))
                .andExpect(jsonPath("$.data.payment.amount").value(134000.00))
                .andReturn();

        long orderId = responseDataId(orderResult);

        mockMvc.perform(get(COUPONS_PATH + "/me/usages")
                        .header("Authorization", "Bearer " + customerToken)
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].couponCode").value("ORDER10"))
                .andExpect(jsonPath("$.data.items[0].orderId").value(orderId))
                .andExpect(jsonPath("$.data.items[0].discountAmount").value(10000.00))
                .andExpect(jsonPath("$.data.totalElements").value(1));

        registerCustomer("other@example.com", "StrongPassword123", "Other User");
        String otherToken = loginAccessToken("other@example.com", "StrongPassword123");
        addConfiguredCartItem(otherToken, fixture, 1);
        validateCoupon(otherToken, "ORDER10")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Coupon total usage limit exceeded"));

        addConfiguredCartItem(customerToken, fixture, 1);
        validateCoupon(customerToken, "ORDER10")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Coupon total usage limit exceeded"));
    }

    @Test
    void invalidCouponDuringOrderCreationHasNoOrderPaymentUsageOrCartClearingSideEffects() throws Exception {
        String adminToken = adminAccessToken("admin@example.com");
        CatalogFixture fixture = createCatalogFixture(adminToken);
        registerCustomer("customer@example.com", "StrongPassword123", "Customer User");
        String customerToken = loginAccessToken("customer@example.com", "StrongPassword123");
        long addressId = createAddress(customerToken, "Customer User", "12 Nguyen Trai");
        createCoupon(adminToken, "OFF", "PERCENTAGE", "10.00", null, null, null, null, false);
        addConfiguredCartItem(customerToken, fixture, 1);

        mockMvc.perform(post(ORDERS_PATH)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "addressId": %d,
                                  "couponCode": "OFF"
                                }
                                """.formatted(addressId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Coupon is inactive"));

        mockMvc.perform(get(CART_PATH)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)));

        mockMvc.perform(get(COUPONS_PATH + "/me/usages")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(0)));

        mockMvc.perform(get(ORDERS_PATH)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    private ResultActionsWithStatus validateCoupon(String accessToken, String code) {
        return new ResultActionsWithStatus(() -> mockMvc.perform(post(COUPONS_PATH + "/validate")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "code": "%s"
                        }
                        """.formatted(code))));
    }

    private long createCoupon(
            String accessToken,
            String code,
            String discountType,
            String discountValue,
            String minimumOrderAmount,
            String maximumDiscountAmount,
            Integer totalUsageLimit,
            Integer perUserUsageLimit,
            boolean active
    ) throws Exception {
        return createCoupon(
                accessToken,
                code,
                discountType,
                discountValue,
                minimumOrderAmount,
                maximumDiscountAmount,
                totalUsageLimit,
                perUserUsageLimit,
                null,
                null,
                active
        );
    }

    private long createCoupon(
            String accessToken,
            String code,
            String discountType,
            String discountValue,
            String minimumOrderAmount,
            String maximumDiscountAmount,
            Integer totalUsageLimit,
            Integer perUserUsageLimit,
            Instant startsAt,
            Instant endsAt,
            boolean active
    ) throws Exception {
        MvcResult result = mockMvc.perform(post(ADMIN_COUPONS_PATH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(couponJson(
                                code,
                                discountType,
                                discountValue,
                                minimumOrderAmount,
                                maximumDiscountAmount,
                                totalUsageLimit,
                                perUserUsageLimit,
                                startsAt,
                                endsAt,
                                active
                        )))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
    }

    private String couponJson(
            String code,
            String discountType,
            String discountValue,
            String minimumOrderAmount,
            String maximumDiscountAmount,
            Integer totalUsageLimit,
            Integer perUserUsageLimit,
            Instant startsAt,
            Instant endsAt,
            boolean active
    ) {
        return """
                {
                  "code": "%s",
                  "discountType": "%s",
                  "discountValue": %s,
                  "minimumOrderAmount": %s,
                  "maximumDiscountAmount": %s,
                  "totalUsageLimit": %s,
                  "perUserUsageLimit": %s,
                  "startsAt": %s,
                  "endsAt": %s,
                  "active": %s
                }
                """.formatted(
                code,
                discountType,
                discountValue,
                jsonNumberOrNull(minimumOrderAmount),
                jsonNumberOrNull(maximumDiscountAmount),
                jsonNumberOrNull(totalUsageLimit),
                jsonNumberOrNull(perUserUsageLimit),
                jsonInstantOrNull(startsAt),
                jsonInstantOrNull(endsAt),
                active
        );
    }

    private String jsonNumberOrNull(Object value) {
        return value == null ? "null" : value.toString();
    }

    private String jsonInstantOrNull(Instant value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    private CatalogFixture createCatalogFixture(String adminToken) throws Exception {
        long categoryId = createCategory(adminToken, "Meals", "Lunch menu", 1, true);
        long productId = createProduct(adminToken, categoryId, "Rice Bowl", "Chicken rice bowl", "50000.00", true);
        long largeVariantId = createVariant(adminToken, productId, "Large", "10000.00", true, 1);
        long requiredToppingId = createTopping(adminToken, productId, "Rice choice", "5000.00", true, true, 1);
        long optionalToppingId = createTopping(adminToken, productId, "Egg", "7000.00", false, true, 2);
        return new CatalogFixture(productId, largeVariantId, requiredToppingId, optionalToppingId);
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

    private long createProduct(String accessToken, long categoryId, String name, String description, String basePrice, boolean available) throws Exception {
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

    private long createVariant(String accessToken, long productId, String name, String additionalPrice, boolean available, int displayOrder) throws Exception {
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

    private long createTopping(String accessToken, long productId, String name, String additionalPrice, boolean required, boolean available, int displayOrder) throws Exception {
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
                  "ward": "Ben Thanh",
                  "district": "District 1",
                  "city": "Ho Chi Minh City",
                  "latitude": 10.762622,
                  "longitude": 106.660172
                }
                """.formatted(recipientName, streetAddress);
    }

    private record CatalogFixture(
            long productId,
            long largeVariantId,
            long requiredToppingId,
            long optionalToppingId
    ) {
    }

    @FunctionalInterface
    private interface ThrowingRequest {
        org.springframework.test.web.servlet.ResultActions perform() throws Exception;
    }

    private record ResultActionsWithStatus(ThrowingRequest request) {

        org.springframework.test.web.servlet.ResultActions andExpect(org.springframework.test.web.servlet.ResultMatcher matcher) throws Exception {
            return request.perform().andExpect(matcher);
        }
    }
}
