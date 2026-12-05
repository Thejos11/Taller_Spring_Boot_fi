package com.taskflow.api.security;

import com.taskflow.api.model.Role;
import com.taskflow.api.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.WeakKeyException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Ensambla y firma los JWT (Header + Payload + Signature) usando la clave secreta
 * configurada en el servidor.
 */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;
    private final String issuer;

    public JwtService(
            @Value("${taskflow.security.jwt.secret}") String secret,
            @Value("${taskflow.security.jwt.expiration-ms:28800000}") long expirationMs,
            @Value("${taskflow.security.jwt.issuer:taskflow-api}") String issuer) {
        this.signingKey = buildSigningKey(secret);
        this.expirationMs = expirationMs;
        this.issuer = issuer;
    }

    /**
     * Acepta claves en Base64 (recomendado) o texto plano para facilitar la
     * migración de configuraciones anteriores.
     */
    private static SecretKey buildSigningKey(String secret) {
        try {
            return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        } catch (DecodingException | WeakKeyException ex) {
            return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * Paso 3 del flujo: el servidor firma el token con su clave secreta.
     * El payload incluye sub (id), username, name, admin, role, iat y exp.
     */
    public String generateToken(User user) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusMillis(expirationMs);

        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("username", user.getUsername())
                .claim("name", user.getUsername())
                .claim("admin", user.getRole() == Role.ADMIN)
                .claim("role", user.getRole().name())
                .issuer(issuer)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        Claims claims = parseClaims(token);
        String username = claims.get("username", String.class);
        // Compatibilidad con tokens antiguos cuyo "sub" era el username.
        return username != null ? username : claims.getSubject();
    }

    public Instant extractExpiration(String token) {
        return parseClaims(token).getExpiration().toInstant();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Claims claims = parseClaims(token);
            String tokenUsername = claims.get("username", String.class);
            if (tokenUsername == null) {
                tokenUsername = claims.getSubject();
            }
            return tokenUsername.equals(userDetails.getUsername())
                    && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
