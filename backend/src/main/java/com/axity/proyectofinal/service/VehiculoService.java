package com.axity.proyectofinal.service;

import com.axity.proyectofinal.dto.request.VehiculoRequest;
import com.axity.proyectofinal.dto.request.VehiculoEstadoRequest;
import com.axity.proyectofinal.dto.response.PageResponse;
import com.axity.proyectofinal.dto.response.VehiculoResponse;
import com.axity.proyectofinal.enums.EstadoVehiculo;

import org.springframework.data.domain.Pageable;

public interface VehiculoService {

    PageResponse<VehiculoResponse> listar(
            String busqueda,
            EstadoVehiculo estado,
            Long categoriaId,
            Pageable pageable
    );

    VehiculoResponse obtenerPorId(Long id);

    VehiculoResponse crear(VehiculoRequest request);

    VehiculoResponse actualizar(
            Long id,
            VehiculoRequest request
    );

    VehiculoResponse cambiarEstado(
            Long id,
            VehiculoEstadoRequest request
    );
}