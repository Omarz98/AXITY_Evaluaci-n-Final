package com.axity.proyectofinal.dto.request;

import com.axity.proyectofinal.enums.EstadoVehiculo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VehiculoEstadoRequest(

        @NotNull(message = "El estado es obligatorio")
        EstadoVehiculo estado,

        @NotBlank(message = "La condición física es obligatoria")
        @Size(max = 500)
        String condicionActual

) {
}