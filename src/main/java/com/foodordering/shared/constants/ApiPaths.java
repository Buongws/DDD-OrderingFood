package com.foodordering.shared.constants;

public final class ApiPaths {

    private ApiPaths() {
    }

    public static final String API_V1 = "/api/v1";

    public static final String AUTH = API_V1 + "/auth";
    public static final String USERS = API_V1 + "/users";
    public static final String CUSTOMERS = API_V1 + "/customers";
    public static final String CATALOG = API_V1 + "/catalog";
    public static final String CART = API_V1 + "/cart";
    public static final String ORDERS = API_V1 + "/orders";
    public static final String NOTIFICATIONS = API_V1 + "/notifications";
    public static final String COUPONS = API_V1 + "/coupons";
    public static final String ADMIN = API_V1 + "/admin";
    public static final String ADMIN_CATALOG = ADMIN + "/catalog";
    public static final String ADMIN_ORDERS = ADMIN + "/orders";
    public static final String ADMIN_COUPONS = ADMIN + "/coupons";
    public static final String ADMIN_ANALYTICS = ADMIN + "/analytics";

    public static final String REGISTER = "/register";
    public static final String LOGIN = "/login";
    public static final String REFRESH = "/refresh";
    public static final String LOGOUT = "/logout";
    public static final String FORGOT_PASSWORD = "/forgot-password";
    public static final String RESET_PASSWORD = "/reset-password";
    public static final String ME = "/me";
    public static final String ADDRESSES = "/addresses";
    public static final String CATEGORIES = "/categories";
    public static final String PRODUCTS = "/products";
    public static final String PRODUCT_REVIEWS = API_V1 + PRODUCTS + "/{productId}/reviews";
    public static final String PRODUCT_REVIEWS_ALL = API_V1 + PRODUCTS + "/*/reviews";

    public static final String AUTH_REGISTER = AUTH + REGISTER;
    public static final String AUTH_LOGIN = AUTH + LOGIN;
    public static final String AUTH_REFRESH = AUTH + REFRESH;
    public static final String AUTH_LOGOUT = AUTH + LOGOUT;
    public static final String AUTH_FORGOT_PASSWORD = AUTH + FORGOT_PASSWORD;
    public static final String AUTH_RESET_PASSWORD = AUTH + RESET_PASSWORD;
    public static final String ADMIN_ALL = ADMIN + "/**";
    public static final String CATALOG_ALL = CATALOG + "/**";
    public static final String CUSTOMER_ADDRESSES = CUSTOMERS + ME + ADDRESSES;

    public static final String SWAGGER_UI = "/swagger-ui.html";
    public static final String SWAGGER_UI_ALL = "/swagger-ui/**";
    public static final String API_DOCS_ALL = "/v3/api-docs/**";
}
