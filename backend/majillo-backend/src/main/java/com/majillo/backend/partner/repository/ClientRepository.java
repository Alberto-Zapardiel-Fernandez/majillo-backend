package com.majillo.backend.partner.repository;

import com.majillo.backend.partner.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Acceso persistente a clientes.
 */
public interface ClientRepository extends JpaRepository<Client, UUID> {

    /**
     * Busca clientes filtrando opcionalmente los inactivos.
     *
     * @param activeOnly si solo deben devolverse activos
     * @return clientes ordenados por nombre
     */
    List<Client> findAllByActiveTrueOrderByNameAsc();

    /**
     * Busca todos los clientes ordenados por nombre.
     *
     * @return todos los clientes
     */
    List<Client> findAllByOrderByNameAsc();
}
