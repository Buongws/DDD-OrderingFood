package com.foodordering.identity.application;

public interface OpaqueTokenService {

    String generateToken();

    String hash(String token);
}
