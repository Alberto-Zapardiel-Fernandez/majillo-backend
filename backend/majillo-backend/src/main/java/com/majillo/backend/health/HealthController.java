package com.majillo.backend.health;

import com.majillo.backend.api.dto.HealthResponse;
import com.majillo.backend.api.generated.HealthApi;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint público mínimo para comprobar que la API está disponible.
 */
@RestController
@RequestMapping("/api/v1")
public class HealthController implements HealthApi {

    /**
     * Devuelve el estado de disponibilidad de la API.
     *
     * @return respuesta con estado UP
     */
    @Override
    public ResponseEntity<HealthResponse> getHealth() {
        return ResponseEntity.ok(new HealthResponse().status("UP"));
    }
}
