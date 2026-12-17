package com.axity.proyectofinal.mapper;

import com.axity.proyectofinal.dto.request.ClienteRequest;
import com.axity.proyectofinal.dto.response.ClienteResponse;
import com.axity.proyectofinal.entity.Cliente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ClienteMapperTest {

    private ClienteMapper clienteMapper;

    @BeforeEach
    void setUp() {
        clienteMapper = new ClienteMapper();
    }

    @Test
    @DisplayName("Debe convertir un request en una entidad Cliente")
    void debeConvertirRequestEnEntidad() {

        // Arrange
        ClienteRequest request = new ClienteRequest(
                " Carlos Hernández ",
                " Ciudad de México ",
                LocalDate.of(1995, 8, 20),
                "5598765432"
        );

        // Act
        Cliente cliente = clienteMapper.toEntity(request);

        // Assert
        assertThat(cliente.getNombreCompleto())
                .isEqualTo("Carlos Hernández");

        assertThat(cliente.getDireccion())
                .isEqualTo("Ciudad de México");

        assertThat(cliente.getFechaNacimiento())
                .isEqualTo(LocalDate.of(1995, 8, 20));

        assertThat(cliente.getTelefono())
                .isEqualTo("5598765432");

        assertThat(cliente.getActivo()).isTrue();

        assertThat(cliente.getId()).isNull();
    }

    @Test
    @DisplayName("Debe convertir una entidad en ClienteResponse")
    void debeConvertirEntidadEnResponse() {

        // Arrange
        OffsetDateTime fechaCreacion = OffsetDateTime.now();

        Cliente cliente = Cliente.builder()
                .id(1L)
                .nombreCompleto("Carlos Hernández")
                .direccion("Ciudad de México")
                .fechaNacimiento(LocalDate.of(1995, 8, 20))
                .telefono("5598765432")
                .activo(true)
                .fechaCreacion(fechaCreacion)
                .build();

        // Act
        ClienteResponse response =
                clienteMapper.toResponse(cliente);

        // Assert
        assertThat(response.id()).isEqualTo(1L);

        assertThat(response.nombreCompleto())
                .isEqualTo("Carlos Hernández");

        assertThat(response.direccion())
                .isEqualTo("Ciudad de México");

        assertThat(response.fechaNacimiento())
                .isEqualTo(cliente.getFechaNacimiento());

        assertThat(response.telefono())
                .isEqualTo(cliente.getTelefono());

        assertThat(response.activo()).isTrue();

        assertThat(response.fechaCreacion())
                .isEqualTo(fechaCreacion);
    }

    @Test
    @DisplayName("Debe actualizar los datos sin modificar el ID ni el estado")
    void debeActualizarEntidad() {

        // Arrange
        OffsetDateTime fechaCreacion = OffsetDateTime.now();

        Cliente cliente = Cliente.builder()
                .id(1L)
                .nombreCompleto("Nombre anterior")
                .direccion("Dirección anterior")
                .fechaNacimiento(LocalDate.of(1990, 1, 1))
                .telefono("5512345678")
                .activo(false)
                .fechaCreacion(fechaCreacion)
                .build();

        ClienteRequest request = new ClienteRequest(
                "Carlos Hernández",
                "Av. Reforma 120",
                LocalDate.of(1995, 8, 20),
                "5598765432"
        );

        // Act
        clienteMapper.actualizarEntidad(cliente, request);

        // Assert
        assertThat(cliente.getNombreCompleto())
                .isEqualTo("Carlos Hernández");

        assertThat(cliente.getDireccion())
                .isEqualTo("Av. Reforma 120");

        assertThat(cliente.getTelefono())
                .isEqualTo("5598765432");

        assertThat(cliente.getFechaNacimiento())
                .isEqualTo(request.fechaNacimiento());

        assertThat(cliente.getId()).isEqualTo(1L);

        assertThat(cliente.getActivo()).isFalse();

        assertThat(cliente.getFechaCreacion())
                .isEqualTo(fechaCreacion);
    }
}