package com.axity.proyectofinal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(
                message = "El número de empleado es obligatorio"
        )
        @Size(max = 30)
        String numeroEmpleado,

        @NotBlank(
                message = "La contraseña es obligatoria"
        )
        @Size(max = 72)
        String password

) {
}
