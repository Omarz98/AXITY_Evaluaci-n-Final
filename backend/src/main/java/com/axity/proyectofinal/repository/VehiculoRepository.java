package com.axity.proyectofinal.repository;

import com.axity.proyectofinal.entity.Vehiculo;
import com.axity.proyectofinal.enums.EstadoVehiculo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehiculoRepository
        extends JpaRepository<Vehiculo, Long> {

    List<Vehiculo> findByEstado(EstadoVehiculo estado);

    List<Vehiculo> findByCategoria_Id(Long categoriaId);

    Optional<Vehiculo> findByPlaca(String placa);

    boolean existsByPlaca(String placa);

    long countByEstado(EstadoVehiculo estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehiculo v WHERE v.id = :id")
    Optional<Vehiculo> buscarPorIdConBloqueo(
            @Param("id") Long id
    );
}
