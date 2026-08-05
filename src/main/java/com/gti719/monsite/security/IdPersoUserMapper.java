package com.gti719.monsite.security;

import com.gti719.monsite.model.AuthenticatedUser;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class IdPersoUserMapper implements ProviderUserMapper {

    @Override
    public boolean supports(String provider) {
        return "idperso".equalsIgnoreCase(provider);
    }

    @Override
    public AuthenticatedUser map(Map<String, Object> attributes) {
        return new AuthenticatedUser(
                "idperso",
                stringValue(attributes.get("sub")),
                stringValue(attributes.get("name")),
                stringValue(attributes.get("email")),
                null
        );
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }
}
