package com.axity.proyectofinal.service;

import com.axity.proyectofinal.dto.request.ClienteRequest;
import com.axity.proyectofinal.dto.response.ClienteResponse;
import com.axity.proyectofinal.dto.response.PageResponse;

import org.springframework.data.domain.Pageable;

public interface ClienteService {

    PageResponse<ClienteResponse> listar(
            String busqueda,
            Boolean activo,
            Pageable pageable
    );

    ClienteResponse obtenerPorId(Long id);

    ClienteResponse crear(ClienteRequest request);

    ClienteResponse actualizar(
            Long id,
            ClienteRequest request
    );

    ClienteResponse desactivar(Long id);

    ClienteResponse activar(Long id);
}