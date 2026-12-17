package com.axity.proyectofinal.dto.response;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record ClienteResponse(

        Long id,
        String nombreCompleto,
        String direccion,
        LocalDate fechaNacimiento,
        String telefono,
        Boolean activo,
        OffsetDateTime fechaCreacion

) {
}