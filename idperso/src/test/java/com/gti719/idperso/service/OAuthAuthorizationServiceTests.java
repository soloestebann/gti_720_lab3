package com.gti719.idperso.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OAuthAuthorizationServiceTests {

    @Test
    void authorizationCodeCanOnlyBeUsedOnce() {
        OAuthAuthorizationService service =
                new OAuthAuthorizationService(120, 1800);
        String code = service.createAuthorizationCode(
                "student@example.com",
                "monsite-client",
                "http://localhost:8080/login/oauth2/code/idperso"
        );

        OAuthAuthorizationService.TokenExchangeResult firstExchange =
                service.exchangeCode(code, "monsite-client",
                        "http://localhost:8080/login/oauth2/code/idperso");
        OAuthAuthorizationService.TokenExchangeResult secondExchange =
                service.exchangeCode(code, "monsite-client",
                        "http://localhost:8080/login/oauth2/code/idperso");

        assertTrue(firstExchange.success());
        assertFalse(secondExchange.success());
    }

    @Test
    void expiredAuthorizationCodeIsRefused() {
        OAuthAuthorizationService service =
                new OAuthAuthorizationService(-1, 1800);
        String code = service.createAuthorizationCode(
                "student@example.com",
                "monsite-client",
                "http://localhost:8080/login/oauth2/code/idperso"
        );

        OAuthAuthorizationService.TokenExchangeResult exchange =
                service.exchangeCode(code, "monsite-client",
                        "http://localhost:8080/login/oauth2/code/idperso");

        assertFalse(exchange.success());
    }
}
