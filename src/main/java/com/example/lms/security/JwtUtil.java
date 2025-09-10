package com.example.lms.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;

/**
 * Jwt utility bean for generating and validating JWT tokens.
 *
 * - It prefers a configured secret (property: jwt.secret) only if that secret
 *   is long enough for HS256 (>= 32 bytes when using simple UTF-8 bytes).
 * - Otherwise it generates a secure random key via Keys.secretKeyFor(HS256).
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret:}")            // optional property
    private String secretString;

    @Value("${jwt.expiration-ms:3600000}") // default 1 hour
    private long expirationMs;

    private Key key;

    @PostConstruct
    public void init() {
        // If user supplied a sufficiently long secret, use it; otherwise generate a secure one
        if (secretString != null && !secretString.isBlank()) {
            byte[] bytes = secretString.getBytes();
            if (bytes.length >= 32) { // 256 bits required for HS256
                key = Keys.hmacShaKeyFor(bytes);
            } else {
                // fallback to secure generated key (avoid weak key)
                key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
                System.out.println("WARN: Provided jwt.secret is too short. Using a generated secure key instead.");
            }
        } else {
            key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
            System.out.println("INFO: No jwt.secret provided. Using a generated secure key.");
        }
    }

    public String generateToken(String username) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private Claims getAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = getAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String extractUsername(String token) {
        try {
            return extractClaim(token, Claims::getSubject);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public Date extractExpiration(String token) {
        try {
            return extractClaim(token, Claims::getExpiration);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public boolean isTokenExpired(String token) {
        Date exp = extractExpiration(token);
        if (exp == null) return true;
        return exp.before(new Date());
    }

    /**
     * Validates the token and returns the username if valid, otherwise null.
     */
    public String validateAndGetUsername(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            // parse and verify signature + expiration
            String username = extractUsername(token);
            if (username == null || isTokenExpired(token)) return null;
            return username;
        } catch (JwtException | IllegalArgumentException e) {
            // invalid token
            return null;
        }
    }
}
