package com.majillo.backend.auth.service;

import com.majillo.backend.api.dto.AuthResponse;
import com.majillo.backend.api.dto.LoginRequest;
import com.majillo.backend.auth.entity.AppUser;
import com.majillo.backend.auth.entity.RefreshSession;
import com.majillo.backend.auth.repository.AppUserRepository;
import com.majillo.backend.auth.repository.RefreshSessionRepository;
import com.majillo.backend.auth.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;

/**
 * Coordina login, renovación y revocación de sesiones.
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final RefreshSessionRepository refreshSessionRepository;
    private final JwtService jwtService;
    private final TokenHashService tokenHashService;
    private final long refreshTokenDays;
    private final String refreshCookieName;
    private final boolean secureCookie;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
        AuthenticationManager authenticationManager,
        AppUserRepository userRepository,
        RefreshSessionRepository refreshSessionRepository,
        JwtService jwtService,
        TokenHashService tokenHashService,
        @Value("${application.security.jwt.refresh-token-days}") long refreshTokenDays,
        @Value("${application.security.refresh-cookie-name}") String refreshCookieName,
        @Value("${application.security.secure-cookie}") boolean secureCookie
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.refreshSessionRepository = refreshSessionRepository;
        this.jwtService = jwtService;
        this.tokenHashService = tokenHashService;
        this.refreshTokenDays = refreshTokenDays;
        this.refreshCookieName = refreshCookieName;
        this.secureCookie = secureCookie;
    }

    /**
     * Autentica credenciales y crea una sesión renovable.
     *
     * @param request credenciales
     * @param response respuesta HTTP donde se añade la cookie
     * @return access token
     */
    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        String email = normalizeEmail(request.getEmail());
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, request.getPassword())
        );
        AppUser user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new IllegalStateException("Usuario autenticado no encontrado"));
        String refreshToken = createRefreshSession(user);
        writeRefreshCookie(response, refreshToken);
        return new AuthResponse(jwtService.createAccessToken(user));
    }

    /**
     * Rota un refresh token válido y revoca el anterior.
     *
     * @param refreshToken token de la cookie
     * @param response respuesta HTTP
     * @return nuevo access token
     */
    @Transactional
    public AuthResponse refresh(String refreshToken, HttpServletResponse response) {
        RefreshSession session = refreshSessionRepository.findByTokenHash(tokenHashService.hash(refreshToken))
            .orElseThrow(() -> new IllegalArgumentException("Sesión no válida"));
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (!session.isUsableAt(now)) {
            throw new IllegalArgumentException("Sesión caducada o revocada");
        }
        session.revoke(now);
        String newRefreshToken = createRefreshSession(session.getUser());
        writeRefreshCookie(response, newRefreshToken);
        return new AuthResponse(jwtService.createAccessToken(session.getUser()));
    }

    /**
     * Revoca la sesión asociada a un refresh token.
     *
     * @param refreshToken token de la cookie, si existe
     * @param response respuesta HTTP
     */
    @Transactional
    public void logout(String refreshToken, HttpServletResponse response) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshSessionRepository.findByTokenHash(tokenHashService.hash(refreshToken))
                .ifPresent(session -> session.revoke(OffsetDateTime.now(ZoneOffset.UTC)));
        }
        response.addHeader("Set-Cookie", expiredCookie().toString());
    }

    private String createRefreshSession(AppUser user) {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        OffsetDateTime expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plusDays(refreshTokenDays);
        refreshSessionRepository.save(new RefreshSession(user, tokenHashService.hash(token), expiresAt));
        return token;
    }

    private void writeRefreshCookie(HttpServletResponse response, String token) {
        response.addHeader("Set-Cookie", ResponseCookie.from(refreshCookieName, token)
            .httpOnly(true)
            .secure(secureCookie)
            .sameSite("Strict")
            .path("/api/v1/auth")
            .maxAge(java.time.Duration.ofDays(refreshTokenDays))
            .build()
            .toString());
    }

    private ResponseCookie expiredCookie() {
        return ResponseCookie.from(refreshCookieName, "")
            .httpOnly(true)
            .secure(secureCookie)
            .sameSite("Strict")
            .path("/api/v1/auth")
            .maxAge(0)
            .build();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(java.util.Locale.ROOT);
    }
}
