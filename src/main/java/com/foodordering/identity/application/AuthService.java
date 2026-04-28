package com.foodordering.identity.application;

public interface AuthService {

    UserProfile registerCustomer(String email, String rawPassword, String fullName);

    AuthResult login(String email, String rawPassword);

    UserProfile getCurrentProfile(String email);
}
