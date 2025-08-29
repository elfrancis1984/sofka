package com.sofka.identity.repository;

import com.sofka.identity.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByClienteUuid(UUID uuid);
}

