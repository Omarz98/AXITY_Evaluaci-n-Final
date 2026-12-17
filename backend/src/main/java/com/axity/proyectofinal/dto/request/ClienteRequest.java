package com.axity.proyectofinal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ClienteRequest(

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 150, message = "El nombre no debe superar 150 caracteres")
        String nombreCompleto,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 300, message = "La dirección no debe superar 300 caracteres")
        String direccion,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        LocalDate fechaNacimiento,

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 25, message = "El teléfono no debe superar 25 caracteres")
        @Pattern(
                regexp = "^\\+?[0-9][0-9 ()-]{5,24}$",
                message = "El formato del teléfono no es válido"
        )
        String telefono

) {
}