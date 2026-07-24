package com.gti719.monsite.security;

import com.gti719.monsite.model.AuthenticatedUser;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class GithubUserMapper implements ProviderUserMapper {

    @Override
    public boolean supports(String provider) {
        return "github".equalsIgnoreCase(provider);
    }

    @Override
    public AuthenticatedUser map(Map<String, Object> attributes) {

        String name = stringValue(attributes.get("name"));

        // Certains utilisateurs GitHub n'ont pas défini de nom public.
        // Dans ce cas, nous affichons leur nom d'utilisateur.
        if (name == null || name.isBlank()) {
            name = stringValue(attributes.get("login"));
        }

        return new AuthenticatedUser(
                "github",
                stringValue(attributes.get("id")),
                name,
                stringValue(attributes.get("email")),
                stringValue(attributes.get("avatar_url"))
        );
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }
}