package com.example.oidc;

import java.util.Map;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebController {

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
            "project", "Spring Boot + Keycloak + OpenID Connect",
            "login", "Acesse /oauth2/authorization/keycloak para iniciar o login OIDC.",
            "profile", "Após autenticar, acesse /web/profile."
        );
    }

    @GetMapping("/web/profile")
    public Map<String, Object> profile(@AuthenticationPrincipal OidcUser user) {
        return Map.of(
            "name", user.getFullName() == null ? user.getSubject() : user.getFullName(),
            "email", user.getEmail() == null ? "" : user.getEmail(),
            "subject", user.getSubject(),
            "issuer", user.getIssuer().toString(),
            "claims", user.getClaims()
        );
    }
}