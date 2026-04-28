package com.foodordering.identity.application;

import com.foodordering.identity.domain.UserAccount;

public interface TokenIssuer {

    String issueAccessToken(UserAccount user);
}
