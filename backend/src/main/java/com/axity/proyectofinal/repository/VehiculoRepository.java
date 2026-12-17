package com.axity.proyectofinal.repository;

import com.axity.proyectofinal.entity.Vehiculo;
import com.axity.proyectofinal.enums.EstadoVehiculo;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculoRepository
        extends JpaRepository<Vehiculo, Long> {

    List<Vehiculo> findByEstado(
            EstadoVehiculo estado
    );

    List<Vehiculo> findByCategoria_Id(
            Long categoriaId
    );

    Optional<Vehiculo> findByPlaca(
            String placa
    );

    boolean existsByPlaca(
            String placa
    );

    boolean existsByPlacaAndIdNot(
            String placa,
            Long id
    );

    long countByEstado(
            EstadoVehiculo estado
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT v
            FROM Vehiculo v
            WHERE v.id = :id
            """)
    Optional<Vehiculo> buscarPorIdConBloqueo(
            @Param("id") Long id
    );

    @EntityGraph(attributePaths = {"categoria"})
    @Query("""
            SELECT v
            FROM Vehiculo v
            WHERE (
                :estado IS NULL
                OR v.estado = :estado
            )
            AND (
                :categoriaId IS NULL
                OR v.categoria.id = :categoriaId
            )
            AND (
                LOWER(v.marca)
                    LIKE LOWER(CONCAT('%', :busqueda, '%'))
                OR LOWER(v.modelo)
                    LIKE LOWER(CONCAT('%', :busqueda, '%'))
                OR LOWER(v.placa)
                    LIKE LOWER(CONCAT('%', :busqueda, '%'))
            )
            """)
    Page<Vehiculo> buscarVehiculos(
            @Param("busqueda") String busqueda,
            @Param("estado") EstadoVehiculo estado,
            @Param("categoriaId") Long categoriaId,
            Pageable pageable
    );
}