package com.axity.proyectofinal.repository;

import com.axity.proyectofinal.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClienteRepository
        extends JpaRepository<Cliente, Long> {

    List<Cliente> findByActivoTrue();

    List<Cliente>
    findByNombreCompletoContainingIgnoreCaseAndActivoTrue(
            String nombre
    );
}
