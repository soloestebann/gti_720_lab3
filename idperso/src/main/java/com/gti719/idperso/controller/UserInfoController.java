package com.gti719.idperso.controller;

import com.gti719.idperso.model.IdPersoUser;
import com.gti719.idperso.repository.IdPersoUserRepository;
import com.gti719.idperso.service.OAuthAuthorizationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class UserInfoController {

    private final OAuthAuthorizationService authorizationService;
    private final IdPersoUserRepository users;

    public UserInfoController(OAuthAuthorizationService authorizationService,
                              IdPersoUserRepository users) {
        this.authorizationService = authorizationService;
        this.users = users;
    }

    @GetMapping("/api/userinfo")
    public ResponseEntity<Map<String, Object>> userInfo(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return unauthorized();
        }

        // Le jeton permet de retrouver le compte qui a autorisé MONSITE.
        String email = authorizationService.findUserEmail(
                authorization.substring("Bearer ".length()));

        if (email == null) {
            return unauthorized();
        }

        IdPersoUser user = users.findByEmailIgnoreCase(email).orElse(null);

        if (user == null) {
            return unauthorized();
        }

        return ResponseEntity.ok(Map.of(
                "sub", user.getId().toString(),
                "name", user.getName(),
                "email", user.getEmail()
        ));
    }

    private ResponseEntity<Map<String, Object>> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", "invalid_token"
        ));
    }
}
