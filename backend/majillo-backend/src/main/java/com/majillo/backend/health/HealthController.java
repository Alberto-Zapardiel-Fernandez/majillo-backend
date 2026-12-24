package com.majillo.backend.health;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint público mínimo para comprobar que la API está disponible.
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    /**
     * Devuelve el estado de disponibilidad de la API.
     *
     * @return respuesta con estado UP
     */
    @GetMapping
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
