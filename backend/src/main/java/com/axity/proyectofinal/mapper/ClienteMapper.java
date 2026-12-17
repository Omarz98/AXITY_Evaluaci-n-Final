package com.axity.proyectofinal.mapper;

import com.axity.proyectofinal.dto.request.ClienteRequest;
import com.axity.proyectofinal.dto.response.ClienteResponse;
import com.axity.proyectofinal.entity.Cliente;

import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteRequest request) {

        return Cliente.builder()
                .nombreCompleto(request.nombreCompleto().trim())
                .direccion(request.direccion().trim())
                .fechaNacimiento(request.fechaNacimiento())
                .telefono(request.telefono().trim())
                .activo(true)
                .build();
    }

    public ClienteResponse toResponse(Cliente cliente) {

        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombreCompleto(),
                cliente.getDireccion(),
                cliente.getFechaNacimiento(),
                cliente.getTelefono(),
                cliente.getActivo(),
                cliente.getFechaCreacion()
        );
    }

    public void actualizarEntidad(
            Cliente cliente,
            ClienteRequest request
    ) {

        cliente.setNombreCompleto(
                request.nombreCompleto().trim()
        );

        cliente.setDireccion(
                request.direccion().trim()
        );

        cliente.setFechaNacimiento(
                request.fechaNacimiento()
        );

        cliente.setTelefono(
                request.telefono().trim()
        );
    }
}