package com.axity.proyectofinal.service;

import com.axity.proyectofinal.dto.response.CategoriaResponse;

import java.util.List;

public interface CategoriaService {

    List<CategoriaResponse> listar();

    CategoriaResponse obtenerPorId(Long id);
}