package com.axity.proyectofinal.repository;

import com.axity.proyectofinal.entity.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmpleadoRepository
        extends JpaRepository<Empleado, Long> {

    Optional<Empleado> findByNumeroEmpleado(
            String numeroEmpleado
    );

    boolean existsByNumeroEmpleado(
            String numeroEmpleado
    );
}
