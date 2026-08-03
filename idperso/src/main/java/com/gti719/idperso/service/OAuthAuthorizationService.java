package com.gti719.idperso.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OAuthAuthorizationService {

    private final SecureRandom secureRandom = new SecureRandom();
    // Les codes et jetons sont gardés en mémoire pour ce laboratoire.
    private final Map<String, AuthorizationCode> authorizationCodes = new ConcurrentHashMap<>();
    private final Map<String, AccessToken> accessTokens = new ConcurrentHashMap<>();
    private final long codeLifetimeSeconds;
    private final long tokenLifetimeSeconds;

    public OAuthAuthorizationService(
            @Value("${idperso.oauth.authorization-code-lifetime-seconds}")
            long codeLifetimeSeconds,
            @Value("${idperso.oauth.access-token-lifetime-seconds}")
            long tokenLifetimeSeconds) {
        this.codeLifetimeSeconds = codeLifetimeSeconds;
        this.tokenLifetimeSeconds = tokenLifetimeSeconds;
    }

    public String createAuthorizationCode(String userEmail,
                                          String clientId,
                                          String redirectUri) {
        String value = randomValue();
        authorizationCodes.put(value, new AuthorizationCode(
                userEmail,
                clientId,
                redirectUri,
                Instant.now().plusSeconds(codeLifetimeSeconds)
        ));
        return value;
    }

    public TokenExchangeResult exchangeCode(String code,
                                            String clientId,
                                            String redirectUri) {
        // Retirer le code dès l'échange empêche sa réutilisation.
        AuthorizationCode authorizationCode = authorizationCodes.remove(code);

        if (authorizationCode == null) {
            return TokenExchangeResult.invalid("Le code est invalide ou déjà utilisé.");
        }

        if (authorizationCode.expiresAt().isBefore(Instant.now())) {
            return TokenExchangeResult.invalid("Le code d’autorisation a expiré.");
        }

        if (!authorizationCode.clientId().equals(clientId)
                || !authorizationCode.redirectUri().equals(redirectUri)) {
            return TokenExchangeResult.invalid("Le code ne correspond pas à ce client.");
        }

        String tokenValue = randomValue();
        Instant expiresAt = Instant.now().plusSeconds(tokenLifetimeSeconds);
        accessTokens.put(tokenValue, new AccessToken(
                authorizationCode.userEmail(), expiresAt));

        return TokenExchangeResult.success(tokenValue, expiresAt);
    }

    public String findUserEmail(String tokenValue) {
        AccessToken accessToken = accessTokens.get(tokenValue);

        if (accessToken == null || accessToken.expiresAt().isBefore(Instant.now())) {
            accessTokens.remove(tokenValue);
            return null;
        }

        return accessToken.userEmail();
    }

    private String randomValue() {
        // Une valeur aléatoire est utilisée plutôt qu'un identifiant prévisible.
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private record AuthorizationCode(String userEmail,
                                     String clientId,
                                     String redirectUri,
                                     Instant expiresAt) {
    }

    private record AccessToken(String userEmail, Instant expiresAt) {
    }

    public record TokenExchangeResult(boolean success,
                                      String accessToken,
                                      Instant expiresAt,
                                      String errorDescription) {

        static TokenExchangeResult success(String accessToken, Instant expiresAt) {
            return new TokenExchangeResult(true, accessToken, expiresAt, null);
        }

        static TokenExchangeResult invalid(String description) {
            return new TokenExchangeResult(false, null, null, description);
        }
    }
}
