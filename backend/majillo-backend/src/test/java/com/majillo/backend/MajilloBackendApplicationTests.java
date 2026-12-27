package com.majillo.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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
     * Verifica que la documentación publica el esquema Bearer para Swagger UI.
     *
     * @throws Exception si falla la petición simulada
     */
    @Test
    void openApiDocumentExposesBearerSecurityScheme() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
            .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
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

    /**
     * Verifica que los datos comerciales requieren autenticación.
     *
     * @throws Exception si falla la petición simulada
     */
    @Test
    void clientsEndpointRejectsAnonymousRequest() throws Exception {
        mockMvc.perform(get("/api/v1/clients"))
            .andExpect(status().isUnauthorized());
    }

    /**
     * Verifica la creación de un cliente mediante el contrato generado.
     *
     * @throws Exception si falla la petición simulada
     */
    @Test
    void clientCanBeCreatedByAuthenticatedUser() throws Exception {
        mockMvc.perform(post("/api/v1/clients")
                .with(user("admin").roles("ADMIN"))
                .contentType("application/json")
                .content("""
                    {"name":"Club Majillo","email":"club@example.com"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Club Majillo"))
            .andExpect(jsonPath("$.active").value(true));
    }

    /**
     * Verifica que los datos obligatorios se validan antes de persistir.
     *
     * @throws Exception si falla la petición simulada
     */
    @Test
    void clientCreationRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/v1/clients")
                .with(user("admin").roles("ADMIN"))
                .contentType("application/json")
                .content("""
                    {"name":" "}
                    """))
            .andExpect(status().isBadRequest());
    }

    /**
     * Verifica la creación de la configuración singleton de la empresa.
     *
     * @throws Exception si falla la petición simulada
     */
    @Test
    void companySettingsCanBeSavedByAuthenticatedUser() throws Exception {
        mockMvc.perform(put("/api/v1/company-settings")
                .with(user("admin").roles("ADMIN"))
                .contentType("application/json")
                .content("""
                    {
                      "legalName":"Majillo Textil",
                      "tradeName":"Majillo",
                      "email":"hola@majillo.com"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tradeName").value("Majillo"));
    }
}
