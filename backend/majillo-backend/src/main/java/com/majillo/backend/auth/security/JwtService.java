package com.majillo.backend.auth.security;

import com.majillo.backend.auth.entity.AppUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Base64;

/**
 * Crea y valida access tokens JWT de corta duración.
 */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final Duration accessTokenLifetime;

    /**
     * Construye el servicio usando una clave Base64 configurada fuera del código.
     *
     * @param encodedSecret clave Base64
     * @param accessTokenMinutes duración del access token en minutos
     */
    public JwtService(
        @Value("${application.security.jwt.secret}") String encodedSecret,
        @Value("${application.security.jwt.access-token-minutes}") long accessTokenMinutes
    ) {
        if (encodedSecret == null || encodedSecret.isBlank()) {
            throw new IllegalStateException("MAJILLO_JWT_SECRET debe estar configurado");
        }
        byte[] keyBytes = Base64.getDecoder().decode(encodedSecret);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("MAJILLO_JWT_SECRET debe contener al menos 32 bytes");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessTokenLifetime = Duration.ofMinutes(accessTokenMinutes);
    }

    /**
     * Genera un token para el usuario indicado.
     *
     * @param user usuario autenticado
     * @return JWT firmado
     */
    public String createAccessToken(AppUser user) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(user.getEmail())
            .claim("roles", user.getRoles().stream().map(role -> role.getCode()).toList())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(accessTokenLifetime)))
            .signWith(signingKey)
            .compact();
    }

    /**
     * Extrae el email del subject tras validar la firma y expiración.
     *
     * @param token JWT recibido
     * @return email del usuario
     */
    public String extractSubject(String token) {
        return parseClaims(token).getSubject();
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
    }
}
