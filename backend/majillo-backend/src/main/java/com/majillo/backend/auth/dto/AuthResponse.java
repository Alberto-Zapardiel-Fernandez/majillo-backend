package com.majillo.backend.auth.dto;

/**
 * Respuesta de autenticación.
 *
 * @param accessToken access token de corta duración
 */
public record AuthResponse(String accessToken) {
}
