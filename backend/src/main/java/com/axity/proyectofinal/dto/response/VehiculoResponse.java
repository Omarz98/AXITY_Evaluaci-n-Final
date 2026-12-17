package com.axity.proyectofinal.dto.response;

import com.axity.proyectofinal.enums.EstadoVehiculo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record VehiculoResponse(

        Long id,
        CategoriaResponse categoria,
        String marca,
        String modelo,
        Integer anio,
        String placa,
        BigDecimal tarifaDiaria,
        EstadoVehiculo estado,
        String condicionActual,
        OffsetDateTime fechaCreacion

) {
}