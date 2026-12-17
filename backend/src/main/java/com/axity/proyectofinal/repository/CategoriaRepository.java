package com.axity.proyectofinal.repository;

import com.axity.proyectofinal.entity.Categoria;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepository
        extends JpaRepository<Categoria, Long> {

    List<Categoria> findByActivoTrue();

    boolean existsByNombreIgnoreCase(String nombre);

    List<Categoria> findByActivoTrueOrderByNombreAsc();
}