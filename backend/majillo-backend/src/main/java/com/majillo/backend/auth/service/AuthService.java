package com.majillo.backend.auth.service;

import com.majillo.backend.api.dto.AuthResponse;
import com.majillo.backend.api.dto.GoogleLoginRequest;
import com.majillo.backend.api.dto.LoginRequest;
import com.majillo.backend.auth.entity.AppUser;
import com.majillo.backend.auth.entity.RefreshSession;
import com.majillo.backend.auth.repository.AppUserRepository;
import com.majillo.backend.auth.repository.RoleRepository;
import com.majillo.backend.auth.repository.RefreshSessionRepository;
import com.majillo.backend.auth.security.JwtService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final RoleRepository roleRepository;
    private final JwtService jwtService;
    private final TokenHashService tokenHashService;
    private final PasswordEncoder passwordEncoder;
    private final GoogleIdTokenVerifier googleTokenVerifier;
    private final long refreshTokenDays;
    private final String refreshCookieName;
    private final boolean secureCookie;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
        AuthenticationManager authenticationManager,
        AppUserRepository userRepository,
        RefreshSessionRepository refreshSessionRepository,
        RoleRepository roleRepository,
        JwtService jwtService,
        TokenHashService tokenHashService,
        PasswordEncoder passwordEncoder,
        @Value("${application.security.jwt.refresh-token-days}") long refreshTokenDays,
        @Value("${application.security.refresh-cookie-name}") String refreshCookieName,
        @Value("${application.security.secure-cookie}") boolean secureCookie,
        @Value("${application.security.google-client-id}") String googleClientId
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.refreshSessionRepository = refreshSessionRepository;
        this.roleRepository = roleRepository;
        this.jwtService = jwtService;
        this.tokenHashService = tokenHashService;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenDays = refreshTokenDays;
        this.refreshCookieName = refreshCookieName;
        this.secureCookie = secureCookie;
        this.googleTokenVerifier = createGoogleTokenVerifier(googleClientId);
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
     * Verifica un token emitido por Google y crea el usuario Majillo como USER si no existe.
     *
     * @param request token de identidad de Google
     * @param response respuesta HTTP donde se añade la cookie
     * @return access token Majillo
     */
    @Transactional
    public AuthResponse loginWithGoogle(GoogleLoginRequest request, HttpServletResponse response) {
        GoogleIdToken.Payload payload = verifyGoogleToken(request.getIdToken());
        String email = normalizeEmail(payload.getEmail());
        AppUser user = userRepository.findByEmailIgnoreCase(email)
            .orElseGet(() -> createGoogleUser(payload, email));
        if (!user.isActive()) {
            throw new BadCredentialsException("El usuario está desactivado");
        }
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

    private GoogleIdToken.Payload verifyGoogleToken(String idToken) {
        if (idToken == null || idToken.isBlank() || googleTokenVerifier == null) {
            throw new BadCredentialsException("Google OAuth no está configurado");
        }
        try {
            GoogleIdToken token = googleTokenVerifier.verify(idToken);
            if (token == null || !Boolean.TRUE.equals(token.getPayload().getEmailVerified())) {
                throw new BadCredentialsException("El token de Google no es válido");
            }
            return token.getPayload();
        } catch (java.io.IOException | java.security.GeneralSecurityException exception) {
            throw new BadCredentialsException("No se pudo verificar el token de Google", exception);
        }
    }

    private AppUser createGoogleUser(GoogleIdToken.Payload payload, String email) {
        String firstName = valueOrDefault(payload.get("given_name"), "Usuario");
        String lastName = valueOrDefault(payload.get("family_name"), "Google");
        AppUser user = new AppUser(
            email,
            passwordEncoder.encode(java.util.UUID.randomUUID().toString()),
            firstName,
            lastName
        );
        user.getRoles().add(roleRepository.findByCode("USER")
            .orElseThrow(() -> new IllegalStateException("El rol USER no existe")));
        return userRepository.save(user);
    }

    private String valueOrDefault(Object value, String fallback) {
        return value instanceof String text && !text.isBlank() ? text.trim() : fallback;
    }

    private GoogleIdTokenVerifier createGoogleTokenVerifier(String clientId) {
        if (clientId == null || clientId.isBlank()) {
            return null;
        }
        try {
            return new GoogleIdTokenVerifier.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JacksonFactory.getDefaultInstance()
            ).setAudience(java.util.List.of(clientId)).build();
        } catch (java.security.GeneralSecurityException | java.io.IOException exception) {
            throw new IllegalStateException("No se pudo configurar la verificación de Google", exception);
        }
    }
}
