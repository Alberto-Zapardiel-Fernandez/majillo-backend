package com.majillo.backend.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * Beans de autenticación basados en usuarios persistidos.
 */
@Configuration
public class AuthenticationBeansConfig {

    /**
     * Expone el gestor de autenticación usado por el servicio de login.
     *
     * @param configuration configuración de Spring Security
     * @return gestor de autenticación
     * @throws Exception si no puede construirse
     */
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Crea el proveedor que verifica contraseñas contra la base de datos.
     *
     * @param userDetailsService servicio de usuarios
     * @param passwordEncoder encoder Argon2id
     * @return proveedor configurado
     */
    @Bean
    AuthenticationProvider authenticationProvider(
        UserDetailsService userDetailsService,
        org.springframework.security.crypto.password.PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }
}
