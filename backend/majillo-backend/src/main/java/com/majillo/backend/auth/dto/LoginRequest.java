package com.majillo.backend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Credenciales de inicio de sesión.
 *
 * @param email email del usuario
 * @param password contraseña en texto plano recibida únicamente durante el login
 */
public record LoginRequest(
    @NotBlank @Email String email,
    @NotBlank String password
) {
}
