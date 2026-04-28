package com.foodordering.customer.api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodordering.customer.infrastructure.persistence.SpringDataCustomerAddressRepository;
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
class CustomerAddressControllerIntegrationTest {

    private static final String ADDRESSES_PATH = "/api/v1/customers/me/addresses";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SpringDataCustomerAddressRepository addressRepository;

    @Autowired
    private SpringDataPasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private SpringDataRefreshTokenRepository refreshTokenRepository;

    @Autowired
    private SpringDataUserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        addressRepository.deleteAll();
        passwordResetTokenRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void addressEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get(ADDRESSES_PATH))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void authenticatedCustomerCanCreateListUpdateAndDeleteAddress() throws Exception {
        registerCustomer("customer@example.com", "StrongPassword123", "Customer One");
        String token = loginAccessToken("customer@example.com", "StrongPassword123");

        MvcResult createResult = mockMvc.perform(post(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(
                                "Customer One",
                                "0900000000",
                                "12 Nguyen Trai",
                                "Ward 1",
                                "District 1",
                                "Ho Chi Minh City",
                                "10.762622",
                                "106.660172"
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.defaultAddress").value(true))
                .andExpect(jsonPath("$.data.latitude").value(10.762622))
                .andExpect(jsonPath("$.data.longitude").value(106.660172))
                .andReturn();

        long addressId = responseDataId(createResult);

        mockMvc.perform(get(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id").value(addressId))
                .andExpect(jsonPath("$.data[0].streetAddress").value("12 Nguyen Trai"));

        mockMvc.perform(put(ADDRESSES_PATH + "/" + addressId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(
                                "Updated Recipient",
                                "0911111111",
                                "99 Le Loi",
                                "Ward 2",
                                "District 3",
                                "Ho Chi Minh City",
                                null,
                                null
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recipientName").value("Updated Recipient"))
                .andExpect(jsonPath("$.data.streetAddress").value("99 Le Loi"))
                .andExpect(jsonPath("$.data.latitude").doesNotExist())
                .andExpect(jsonPath("$.data.longitude").doesNotExist())
                .andExpect(jsonPath("$.data.defaultAddress").value(true));

        mockMvc.perform(delete(ADDRESSES_PATH + "/" + addressId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void customerCanSetOneOwnAddressAsDefaultAndCannotManageAnotherCustomersAddress() throws Exception {
        registerCustomer("owner@example.com", "StrongPassword123", "Owner User");
        registerCustomer("other@example.com", "StrongPassword123", "Other User");
        String ownerToken = loginAccessToken("owner@example.com", "StrongPassword123");
        String otherToken = loginAccessToken("other@example.com", "StrongPassword123");

        long firstAddressId = createAddress(ownerToken, "Owner Home", "1 Home Street");
        long secondAddressId = createAddress(ownerToken, "Owner Office", "2 Office Street");

        mockMvc.perform(get(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].id").value(firstAddressId))
                .andExpect(jsonPath("$.data[0].defaultAddress").value(true))
                .andExpect(jsonPath("$.data[1].id").value(secondAddressId))
                .andExpect(jsonPath("$.data[1].defaultAddress").value(false));

        mockMvc.perform(patch(ADDRESSES_PATH + "/" + secondAddressId + "/default")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(secondAddressId))
                .andExpect(jsonPath("$.data.defaultAddress").value(true));

        mockMvc.perform(get(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(secondAddressId))
                .andExpect(jsonPath("$.data[0].defaultAddress").value(true))
                .andExpect(jsonPath("$.data[1].id").value(firstAddressId))
                .andExpect(jsonPath("$.data[1].defaultAddress").value(false));

        mockMvc.perform(patch(ADDRESSES_PATH + "/" + secondAddressId + "/default")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Address not found"));

        mockMvc.perform(put(ADDRESSES_PATH + "/" + secondAddressId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(
                                "Other User",
                                "0922222222",
                                "Foreign Address",
                                "Ward 5",
                                "District 5",
                                "Ho Chi Minh City",
                                null,
                                null
                        )))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(ADDRESSES_PATH + "/" + secondAddressId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(ADDRESSES_PATH + "/" + secondAddressId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());

        mockMvc.perform(get(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id").value(firstAddressId))
                .andExpect(jsonPath("$.data[0].defaultAddress").value(false));
    }

    @Test
    void addressValidationRejectsIncompleteAndInvalidCoordinatePayloads() throws Exception {
        registerCustomer("validation@example.com", "StrongPassword123", "Validation User");
        String token = loginAccessToken("validation@example.com", "StrongPassword123");

        mockMvc.perform(post(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "recipientName": "",
                                  "phoneNumber": "",
                                  "streetAddress": "",
                                  "ward": "",
                                  "district": "",
                                  "city": "",
                                  "latitude": 91.0,
                                  "longitude": 181.0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value(ADDRESSES_PATH));
    }

    @Test
    void existingCurrentProfileEndpointsStillWorkForAuthenticatedCustomers() throws Exception {
        registerCustomer("profile@example.com", "StrongPassword123", "Profile User");
        String token = loginAccessToken("profile@example.com", "StrongPassword123");

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("profile@example.com"))
                .andExpect(jsonPath("$.data.fullName").value("Profile User"));

        mockMvc.perform(patch("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Updated Profile"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("profile@example.com"))
                .andExpect(jsonPath("$.data.fullName").value("Updated Profile"));
    }

    private long createAddress(String accessToken, String recipientName, String streetAddress) throws Exception {
        MvcResult result = mockMvc.perform(post(ADDRESSES_PATH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(
                                recipientName,
                                "0900000000",
                                streetAddress,
                                "Ward 1",
                                "District 1",
                                "Ho Chi Minh City",
                                null,
                                null
                        )))
                .andExpect(status().isCreated())
                .andReturn();
        return responseDataId(result);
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

    private String addressJson(
            String recipientName,
            String phoneNumber,
            String streetAddress,
            String ward,
            String district,
            String city,
            String latitude,
            String longitude
    ) {
        String latitudeValue = latitude == null ? "null" : latitude;
        String longitudeValue = longitude == null ? "null" : longitude;
        return """
                {
                  "recipientName": "%s",
                  "phoneNumber": "%s",
                  "streetAddress": "%s",
                  "ward": "%s",
                  "district": "%s",
                  "city": "%s",
                  "latitude": %s,
                  "longitude": %s
                }
                """.formatted(
                recipientName,
                phoneNumber,
                streetAddress,
                ward,
                district,
                city,
                latitudeValue,
                longitudeValue
        );
    }
}
