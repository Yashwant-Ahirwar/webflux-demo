package com.example.webflux.demo.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.ArrayList;
import java.util.Date;
import java.util.Set;

@Component
public class JwtUtil {

    private static final String SECRET_KEY = "vXr9+H5Tg+uKjI3A7mJqL1e8N6P4e8V2x1yZq7fGxQs=";
    private static final Key KEY = Keys.hmacShaKeyFor(io.jsonwebtoken.io.Decoders.BASE64.decode(SECRET_KEY));

    // Generate token (same as before)
    public String generateToken(String username, Set<String> roles) {
        return Jwts.builder()
                .setSubject(username)
                .claim("roles", new ArrayList<>(roles))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(KEY)
                .compact();
    }

    // Validate token using the new API
    public Claims validateToken(String token) {
        return Jwts.parserBuilder()     // <-- use parserBuilder()
                .setSigningKey(KEY)     // <-- pass Key here
                .build()
                .parseClaimsJws(token)  // <-- parse token
                .getBody();
    }
}


