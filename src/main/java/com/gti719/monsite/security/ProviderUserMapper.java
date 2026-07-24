package com.gti719.monsite.security;

import com.gti719.monsite.model.AuthenticatedUser;

import java.util.Map;

public interface ProviderUserMapper {

    boolean supports(String provider);

    AuthenticatedUser map(Map<String, Object> attributes);
}