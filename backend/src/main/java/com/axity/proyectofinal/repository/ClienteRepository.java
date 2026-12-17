package com.axity.proyectofinal.repository;

import com.axity.proyectofinal.entity.Cliente;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClienteRepository
        extends JpaRepository<Cliente, Long> {

    List<Cliente> findByActivoTrue();

    List<Cliente>
    findByNombreCompletoContainingIgnoreCaseAndActivoTrue(
            String nombre
    );

    @Query("""
            SELECT c
            FROM Cliente c
            WHERE (:activo IS NULL OR c.activo = :activo)
            AND (
                LOWER(c.nombreCompleto)
                    LIKE LOWER(CONCAT('%', :busqueda, '%'))
                OR c.telefono
                    LIKE CONCAT('%', :busqueda, '%')
            )
            """)
    Page<Cliente> buscarClientes(
            @Param("busqueda") String busqueda,
            @Param("activo") Boolean activo,
            Pageable pageable
    );
}