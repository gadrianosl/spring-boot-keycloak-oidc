package com.example.oidc;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiController {

    @GetMapping("/api/public")
    public Map<String, String> publicEndpoint() {
        return Map.of("message", "Endpoint público da API.");
    }

    @GetMapping("/api/me")
    public Map<String, Object> me(JwtAuthenticationToken authentication) {
        var jwt = authentication.getToken();
        List<String> authorities = authentication.getAuthorities().stream()
            .map(Object::toString)
            .toList();

        return Map.of(
            "subject", jwt.getSubject(),
            "issuer", jwt.getIssuer().toString(),
            "audience", jwt.getAudience(),
            "authorities", authorities
        );
    }

    @GetMapping("/api/admin")
    public Map<String, Object> admin(Authentication authentication) {
        return Map.of(
            "message", "Você possui a role admin.",
            "name", authentication.getName(),
            "authorities", authentication.getAuthorities().stream()
                .map(Object::toString).toList()
        );
    }
}