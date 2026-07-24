package com.gti719.monsite.model;

public record AuthenticatedUser(
        String provider,
        String providerUserId,
        String name,
        String email,
        String pictureUrl
) {
}