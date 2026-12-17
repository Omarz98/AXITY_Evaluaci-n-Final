package com.axity.proyectofinal.service.impl;

import com.axity.proyectofinal.dto.response.CategoriaResponse;
import com.axity.proyectofinal.entity.Categoria;
import com.axity.proyectofinal.exception.RecursoNoEncontradoException;
import com.axity.proyectofinal.repository.CategoriaRepository;
import com.axity.proyectofinal.service.CategoriaService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Override
    public List<CategoriaResponse> listar() {

        return categoriaRepository
                .findByActivoTrueOrderByNombreAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CategoriaResponse obtenerPorId(Long id) {

        Categoria categoria = categoriaRepository
                .findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No existe una categoría con ID: " + id
                        )
                );

        return toResponse(categoria);
    }

    private CategoriaResponse toResponse(Categoria categoria) {

        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion(),
                categoria.getActivo()
        );
    }
}