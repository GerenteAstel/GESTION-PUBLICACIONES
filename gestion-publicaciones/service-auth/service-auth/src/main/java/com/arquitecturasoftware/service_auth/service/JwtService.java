package com.arquitecturasoftware.service_auth.service;

import com.arquitecturasoftware.service_auth.entity.User;
import com.arquitecturasoftware.service_auth.security.JwtProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private Key key;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @PostConstruct
    public void init() {
        System.out.println("JWT Secret: " + jwtProperties.getSecret());
        System.out.println("JWT Expiration: " + jwtProperties.getExpiration());

        if (jwtProperties.getSecret() == null || jwtProperties.getSecret().length() < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 characters long");
        }

        this.key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes());
    }


    public String generateToken(User user) {
        return Jwts.builder()
            .setSubject(user.getEmail())
            .claim("role", user.getRole())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getExpiration()))
            .signWith(key, SignatureAlgorithm.HS256)
            .compact();
    }

    public Map<String, Object> parseToken(String token) {
        Claims claims = Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody();

        return Map.of(
            "email", claims.getSubject(),
            "role", claims.get("role")
        );
    }
}