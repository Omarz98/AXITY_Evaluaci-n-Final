package com.axity.proyectofinal.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record VehiculoRequest(

        @NotNull(message = "La categoría es obligatoria")
        @Positive(message = "La categoría no es válida")
        Long categoriaId,

        @NotBlank(message = "La marca es obligatoria")
        @Size(max = 80)
        String marca,

        @NotBlank(message = "El modelo es obligatorio")
        @Size(max = 80)
        String modelo,

        @NotNull(message = "El año es obligatorio")
        @Min(value = 1900, message = "El año no es válido")
        Integer anio,

        @NotBlank(message = "La placa es obligatoria")
        @Size(max = 20)
        @Pattern(
                regexp = "^[a-zA-Z0-9-]+$",
                message = "La placa contiene caracteres inválidos"
        )
        String placa,

        @NotNull(message = "La tarifa diaria es obligatoria")
        @DecimalMin(
                value = "0.01",
                message = "La tarifa debe ser mayor a cero"
        )
        @Digits(integer = 10, fraction = 2)
        BigDecimal tarifaDiaria,

        @NotBlank(message = "La condición física es obligatoria")
        @Size(max = 500)
        String condicionActual

) {
}