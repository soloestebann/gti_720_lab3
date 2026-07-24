package com.gti719.monsite.controller;

import com.gti719.monsite.model.AuthenticatedUser;
import com.gti719.monsite.security.ProviderUserMapper;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

@Controller
public class ProfileController {

    private final List<ProviderUserMapper> userMappers;

    public ProfileController(List<ProviderUserMapper> userMappers) {
        this.userMappers = userMappers;
    }

    @GetMapping("/profile")
    public String profile(OAuth2AuthenticationToken authentication, Model model
    ) {
        String provider = authentication.getAuthorizedClientRegistrationId();
        Map<String, Object> attributes = authentication.getPrincipal().getAttributes();

        ProviderUserMapper mapper = userMappers.stream()
                .filter(currentMapper ->
                        currentMapper.supports(provider))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Fournisseur non supporté : " + provider
                        )
                );

        AuthenticatedUser authenticatedUser = mapper.map(attributes);

        model.addAttribute("user", authenticatedUser);
        model.addAttribute("attributes", attributes);

        return "profile";
    }

    @GetMapping("/token-info")
    @ResponseBody
    public Map<String, Object> tokenInfo(
            OAuth2AuthenticationToken authentication,
            OAuth2AuthorizedClientService clientService
    ) {
        OAuth2AuthorizedClient client =
                clientService.loadAuthorizedClient(
                        authentication.getAuthorizedClientRegistrationId(),
                        authentication.getName()
                );

        return Map.of(
                "provider",
                authentication.getAuthorizedClientRegistrationId(),

                "tokenType",
                client.getAccessToken().getTokenType().getValue(),

                "issuedAt",
                client.getAccessToken().getIssuedAt(),

                "expiresAt",
                client.getAccessToken().getExpiresAt(),

                "scopes",
                client.getAccessToken().getScopes()
        );
    }
}