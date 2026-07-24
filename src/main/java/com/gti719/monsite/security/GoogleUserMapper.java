package com.gti719.monsite.security;

import com.gti719.monsite.model.AuthenticatedUser;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class GoogleUserMapper implements ProviderUserMapper {

    @Override
    public boolean supports(String provider) {
        return "google".equalsIgnoreCase(provider);
    }

    @Override
    public AuthenticatedUser map(Map<String, Object> attributes) {
        return new AuthenticatedUser(
                "google",
                stringValue(attributes.get("sub")),
                stringValue(attributes.get("name")),
                stringValue(attributes.get("email")),
                stringValue(attributes.get("picture"))
        );
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }
}