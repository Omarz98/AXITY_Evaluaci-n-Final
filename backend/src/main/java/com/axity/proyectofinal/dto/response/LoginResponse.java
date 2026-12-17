package com.axity.proyectofinal.dto.response;

public record LoginResponse(

        String token,
        String tipo,
        long expiresIn,
        EmpleadoResponse empleado

) {
}
