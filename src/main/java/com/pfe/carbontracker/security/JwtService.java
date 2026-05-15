package com.pfe.carbontracker.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    // Min 32 caractères pour HS256
    private static final String SECRET =
            "carbontracker-pfe-secret-key-2024-minimum-256bits";
    private static final long EXPIRATION = 86_400_000L; // 24h

    private Key key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public String generateToken(String email, List<String> roles) {
        String role = (roles != null && !roles.isEmpty()) ? roles.get(0) : "USER";
        role = role.replace("ROLE_", ""); // stocke "ADMIN" pas "ROLE_ADMIN"

        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .claim("roles", List.of(role))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return parse(token).getSubject();
    }

    public boolean isTokenValid(String token, UserDetails ud) {
        try {
            Claims claims = parse(token);
            String subject = claims.getSubject();
            Date expiration = claims.getExpiration();
            // Vérifie sujet + expiration
            return subject.equals(ud.getUsername())
                    && !expiration.before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}