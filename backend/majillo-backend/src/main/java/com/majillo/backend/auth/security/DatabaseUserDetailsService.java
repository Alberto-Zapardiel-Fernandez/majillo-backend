package com.majillo.backend.auth.security;

import com.majillo.backend.auth.entity.AppUser;
import com.majillo.backend.auth.repository.AppUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Adapta los usuarios persistidos al modelo de Spring Security.
 */
@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    public DatabaseUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Carga un usuario por email.
     *
     * @param username email del usuario
     * @return detalles de seguridad
     * @throws UsernameNotFoundException si no existe
     */
    @Override
    public UserDetails loadUserByUsername(String username) {
        AppUser user = userRepository.findByEmailIgnoreCase(username.trim())
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(user.getEmail())
            .password(user.getPasswordHash())
            .authorities(user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getCode()))
                .toList())
            .disabled(!user.isActive())
            .build();
    }
}
