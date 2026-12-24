package com.majillo.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
/**
 * Pruebas de arranque del contexto principal de Majillo.
 */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class MajilloBackendApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Verifica que el contexto de Spring puede inicializarse.
     */
    @Test
    void contextLoads() {
    }

    /**
     * Verifica que el controlador implementa la ruta definida en OpenAPI.
     *
     * @throws Exception si falla la petición simulada
     */
    @Test
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
            .andExpect(status().isOk());
    }

    /**
     * Verifica que la sesión exige un access token válido.
     *
     * @throws Exception si falla la petición simulada
     */
    @Test
    void sessionEndpointRejectsAnonymousRequest() throws Exception {
        mockMvc.perform(get("/api/v1/auth/session"))
            .andExpect(status().isUnauthorized());
    }

    /**
     * Verifica que refresh rechaza peticiones sin cookie.
     *
     * @throws Exception si falla la petición simulada
     */
    @Test
    void refreshEndpointRejectsRequestWithoutCookie() throws Exception {
        mockMvc.perform(post("/api/v1/auth/refresh"))
            .andExpect(status().isUnauthorized());
    }

    /**
     * Verifica que login rechaza credenciales no válidas.
     *
     * @throws Exception si falla la petición simulada
     */
    @Test
    void loginEndpointRejectsInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType("application/json")
                .content("""
                    {"email":"unknown@example.com","password":"invalid-password"}
                    """))
            .andExpect(status().isUnauthorized());
    }
}
