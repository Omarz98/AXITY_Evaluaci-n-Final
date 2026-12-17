package com.axity.proyectofinal.repository;

import com.axity.proyectofinal.entity.Devolucion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DevolucionRepository
        extends JpaRepository<Devolucion, Long> {

    Optional<Devolucion> findByRenta_Id(Long rentaId);

    boolean existsByRenta_Id(Long rentaId);
}
