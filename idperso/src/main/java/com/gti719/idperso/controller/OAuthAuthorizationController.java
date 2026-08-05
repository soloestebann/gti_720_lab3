package com.gti719.idperso.controller;

import com.gti719.idperso.service.OAuthAuthorizationService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
public class OAuthAuthorizationController {

    private final OAuthAuthorizationService authorizationService;
    private final String knownClientId;
    private final String knownRedirectUri;

    public OAuthAuthorizationController(
            OAuthAuthorizationService authorizationService,
            @Value("${idperso.oauth.client-id}") String knownClientId,
            @Value("${idperso.oauth.redirect-uri}") String knownRedirectUri) {
        this.authorizationService = authorizationService;
        this.knownClientId = knownClientId;
        this.knownRedirectUri = knownRedirectUri;
    }

    @GetMapping("/oauth2/authorize")
    public void authorize(
            @RequestParam("response_type") String responseType,
            @RequestParam("client_id") String clientId,
            @RequestParam("redirect_uri") String redirectUri,
            @RequestParam(value = "state", required = false) String state,
            Authentication authentication,
            HttpServletResponse response) throws Exception {

        // Seul MONSITE et son URI de retour peuvent demander un code.
        if (!"code".equals(responseType)
                || !knownClientId.equals(clientId)
                || !knownRedirectUri.equals(redirectUri)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Requête OAuth invalide.");
        }

        // Le code est temporaire et sera échangé contre un jeton par MONSITE.
        String code = authorizationService.createAuthorizationCode(
                authentication.getName(), clientId, redirectUri);

        String location = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("code", code)
                .queryParamIfPresent("state", java.util.Optional.ofNullable(state))
                .build()
                .encode()
                .toUriString();

        response.sendRedirect(location);
    }
}
