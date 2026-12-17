package com.axity.proyectofinal.repository;

import com.axity.proyectofinal.entity.Renta;
import com.axity.proyectofinal.enums.EstadoRenta;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RentaRepository
        extends JpaRepository<Renta, Long> {

    List<Renta> findByEstado(EstadoRenta estado);

    List<Renta> findAllByOrderByFechaCreacionDesc();

    List<Renta> findByCliente_Id(Long clienteId);

    boolean existsByVehiculo_IdAndEstado(
            Long vehiculoId,
            EstadoRenta estado
    );

    long countByEstado(EstadoRenta estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Renta r WHERE r.id = :id")
    Optional<Renta> buscarPorIdConBloqueo(
            @Param("id") Long id
    );
}
