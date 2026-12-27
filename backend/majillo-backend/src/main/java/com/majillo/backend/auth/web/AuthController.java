package com.majillo.backend.auth.web;

import com.majillo.backend.api.dto.AuthResponse;
import com.majillo.backend.api.dto.LoginRequest;
import com.majillo.backend.api.dto.GoogleLoginRequest;
import com.majillo.backend.api.generated.AuthApi;
import com.majillo.backend.auth.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Endpoints de autenticación de la API.
 */
@RestController
@RequestMapping("/api/v1")
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final String refreshCookieName;

    public AuthController(
        AuthService authService,
        @Value("${application.security.refresh-cookie-name}") String refreshCookieName
    ) {
        this.authService = authService;
        this.refreshCookieName = refreshCookieName;
    }

    /**
     * Inicia sesión y devuelve un access token.
     */
    @Override
    public ResponseEntity<AuthResponse> login(
        LoginRequest request
    ) {
        return ResponseEntity.ok(authService.login(request, currentResponse()));
    }

    /**
     * Verifica un ID token de Google e inicia una sesión Majillo.
     */
    @Override
    public ResponseEntity<AuthResponse> loginWithGoogle(
        GoogleLoginRequest request
    ) {
        return ResponseEntity.ok(authService.loginWithGoogle(request, currentResponse()));
    }

    /**
     * Rota el refresh token almacenado en cookie.
     */
    @Override
    public ResponseEntity<AuthResponse> refresh() {
        String refreshToken = refreshTokenFromRequest();
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(authService.refresh(
            refreshToken,
            currentResponse()
        ));
    }

    /**
     * Revoca la sesión actual.
     */
    @Override
    public ResponseEntity<Void> logout() {
        authService.logout(
            refreshTokenFromRequest(),
            currentResponse()
        );
        return ResponseEntity.noContent().build();
    }

    /**
     * Comprueba que el access token actual es válido.
     */
    @Override
    public ResponseEntity<Void> getSession() {
        return ResponseEntity.noContent().build();
    }

    private ServletRequestAttributes currentAttributes() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            throw new IllegalStateException("No hay una petición HTTP servlet activa");
        }
        return attributes;
    }

    private HttpServletResponse currentResponse() {
        HttpServletResponse response = currentAttributes().getResponse();
        if (response == null) {
            throw new IllegalStateException("No hay una respuesta HTTP servlet activa");
        }
        return response;
    }

    private String refreshTokenFromRequest() {
        Cookie[] cookies = currentAttributes().getRequest().getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (refreshCookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
