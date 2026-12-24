package com.majillo.backend.auth.service;

import com.majillo.backend.auth.entity.AppUser;
import com.majillo.backend.auth.repository.AppUserRepository;
import com.majillo.backend.auth.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Crea una única cuenta administradora inicial mediante configuración local.
 */
@Service
public class AdminBootstrapService {

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String firstName;
    private final String lastName;

    public AdminBootstrapService(
        AppUserRepository userRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder,
        @Value("${application.bootstrap-admin.email}") String email,
        @Value("${application.bootstrap-admin.password}") String password,
        @Value("${application.bootstrap-admin.first-name}") String firstName,
        @Value("${application.bootstrap-admin.last-name}") String lastName
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Crea el administrador solo si se han proporcionado todos los datos.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void createInitialAdmin() {
        if (hasMissingConfiguration()) {
            return;
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            return;
        }

        AppUser admin = new AppUser(
            normalizedEmail,
            passwordEncoder.encode(password),
            firstName.trim(),
            lastName.trim()
        );
        roleRepository.findByCode("ADMIN")
            .ifPresentOrElse(
                role -> {
                    admin.getRoles().add(role);
                    userRepository.save(admin);
                },
                () -> {
                    throw new IllegalStateException("El rol ADMIN no existe");
                }
            );
    }

    private boolean hasMissingConfiguration() {
        return isBlank(email) || isBlank(password) || isBlank(firstName) || isBlank(lastName);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
