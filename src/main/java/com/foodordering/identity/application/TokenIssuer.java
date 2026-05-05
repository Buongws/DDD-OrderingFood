package com.foodordering.identity.application;

import com.foodordering.identity.domain.User;

public interface TokenIssuer {

    String issueAccessToken(User user);
}
