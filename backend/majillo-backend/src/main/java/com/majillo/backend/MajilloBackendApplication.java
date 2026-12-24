package com.majillo.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API backend de Majillo.
 */
@SpringBootApplication
public class MajilloBackendApplication {

    /**
     * Inicia la aplicación Spring Boot.
     *
     * @param args argumentos recibidos desde la línea de comandos
     */
    public static void main(String[] args) {
        SpringApplication.run(MajilloBackendApplication.class, args);
    }
}
