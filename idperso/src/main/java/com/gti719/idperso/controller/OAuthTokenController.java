package com.gti719.idperso.controller;

import com.gti719.idperso.service.OAuthAuthorizationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@RestController
public class OAuthTokenController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(OAuthTokenController.class);

    private final OAuthAuthorizationService authorizationService;
    private final String knownClientId;
    private final String knownClientSecret;
    private final String knownRedirectUri;

    public OAuthTokenController(
            OAuthAuthorizationService authorizationService,
            @Value("${idperso.oauth.client-id}") String knownClientId,
            @Value("${idperso.oauth.client-secret}") String knownClientSecret,
            @Value("${idperso.oauth.redirect-uri}") String knownRedirectUri) {
        this.authorizationService = authorizationService;
        this.knownClientId = knownClientId;
        this.knownClientSecret = knownClientSecret;
        this.knownRedirectUri = knownRedirectUri;
    }

    @PostMapping("/oauth2/token")
    public ResponseEntity<Map<String, Object>> token(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authorization,
            @RequestParam("grant_type") String grantType,
            @RequestParam("code") String code,
            @RequestParam("redirect_uri") String redirectUri,
            @RequestParam(value = "client_id", required = false) String clientId,
            @RequestParam(value = "client_secret", required = false) String clientSecret) {

        // Cette route n'accepte que l'échange d'un code d'autorisation.
        if (!"authorization_code".equals(grantType)
                || !knownRedirectUri.equals(redirectUri)
                || !validClientCredentials(authorization, clientId, clientSecret)) {
            LOGGER.warn("Requête de jeton refusée : client ou URI invalide.");
            return error(HttpStatus.UNAUTHORIZED, "invalid_client",
                    "Client OAuth invalide.");
        }

        // Un code déjà utilisé ou expiré est refusé par le service.
        OAuthAuthorizationService.TokenExchangeResult result =
                authorizationService.exchangeCode(code, knownClientId, redirectUri);

        if (!result.success()) {
            LOGGER.warn("Échange du code OAuth refusé : {}", result.errorDescription());
            return error(HttpStatus.BAD_REQUEST, "invalid_grant",
                    result.errorDescription());
        }

        long expiresIn = Duration.between(Instant.now(), result.expiresAt())
                .toSeconds();
        LOGGER.info("Jeton OAuth créé pour MONSITE.");

        return ResponseEntity.ok(Map.of(
                "access_token", result.accessToken(),
                "token_type", "Bearer",
                "expires_in", Math.max(expiresIn, 1)
        ));
    }

    private boolean validClientCredentials(String authorization,
                                           String formClientId,
                                           String formClientSecret) {
        if (authorization == null || !authorization.startsWith("Basic ")) {
            return knownClientId.equals(formClientId)
                    && knownClientSecret.equals(formClientSecret);
        }

        try {
            String decoded = new String(Base64.getDecoder().decode(
                    authorization.substring("Basic ".length())),
                    StandardCharsets.UTF_8);
            int separator = decoded.indexOf(':');

            if (separator < 0) {
                return false;
            }

            String clientId = decoded.substring(0, separator);
            String clientSecret = decoded.substring(separator + 1);
            return knownClientId.equals(clientId)
                    && knownClientSecret.equals(clientSecret);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status,
                                                       String error,
                                                       String description) {
        return ResponseEntity.status(status).body(Map.of(
                "error", error,
                "error_description", description
        ));
    }
}
