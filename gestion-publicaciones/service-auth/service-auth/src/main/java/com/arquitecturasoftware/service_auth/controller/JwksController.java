package com.arquitecturasoftware.service_auth.controller;

import com.arquitecturasoftware.service_auth.security.JwtProperties;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/.well-known")
public class JwksController {

    private final JwtProperties jwtProperties;

    public JwksController(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @GetMapping("/jwks.json")
    public Map<String, Object> getJwks() {
        return Map.of(
            "kty", "oct",
            "alg", "HS256",
            "k", Base64.getEncoder().encodeToString(jwtProperties.getSecret().getBytes())
        );
    }
}