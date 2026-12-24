package com.majillo.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Pruebas de arranque del contexto principal de Majillo.
 */
@SpringBootTest
@ActiveProfiles("test")
class MajilloBackendApplicationTests {

    /**
     * Verifica que el contexto de Spring puede inicializarse.
     */
    @Test
    void contextLoads() {
    }
}
