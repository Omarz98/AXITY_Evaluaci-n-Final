package com.axity.proyectofinal.service.impl;

import com.axity.proyectofinal.dto.request.ClienteRequest;
import com.axity.proyectofinal.dto.response.ClienteResponse;
import com.axity.proyectofinal.dto.response.PageResponse;
import com.axity.proyectofinal.entity.Cliente;
import com.axity.proyectofinal.exception.RecursoNoEncontradoException;
import com.axity.proyectofinal.mapper.ClienteMapper;
import com.axity.proyectofinal.repository.ClienteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    private ClienteServiceImpl clienteService;

    private Cliente cliente;

    private ClienteRequest request;

    @BeforeEach
    void setUp() {

        clienteService = new ClienteServiceImpl(
                clienteRepository,
                new ClienteMapper()
        );

        cliente = Cliente.builder()
                .id(1L)
                .nombreCompleto("Carlos Hernández")
                .direccion("Ciudad de México")
                .fechaNacimiento(LocalDate.of(1995, 8, 20))
                .telefono("5598765432")
                .activo(true)
                .fechaCreacion(OffsetDateTime.now())
                .build();

        request = new ClienteRequest(
                "Carlos Hernández",
                "Av. Reforma 120",
                LocalDate.of(1995, 8, 20),
                "5511122233"
        );
    }

    @Test
    @DisplayName("Debe registrar un cliente activo")
    void debeCrearCliente() {

        // Arrange
        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> {

                    Cliente guardado = invocation.getArgument(0);

                    guardado.setId(1L);
                    guardado.setFechaCreacion(OffsetDateTime.now());

                    return guardado;
                });

        // Act
        ClienteResponse response = clienteService.crear(request);

        // Assert
        assertThat(response.id()).isEqualTo(1L);

        assertThat(response.nombreCompleto())
                .isEqualTo(request.nombreCompleto());

        assertThat(response.direccion())
                .isEqualTo(request.direccion());

        assertThat(response.activo()).isTrue();

        verify(clienteRepository, times(1))
                .save(any(Cliente.class));
    }

    @Test
    @DisplayName("Debe obtener un cliente existente por ID")
    void debeObtenerClientePorId() {

        // Arrange
        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        // Act
        ClienteResponse response =
                clienteService.obtenerPorId(1L);

        // Assert
        assertThat(response.id()).isEqualTo(1L);

        assertThat(response.nombreCompleto())
                .isEqualTo("Carlos Hernández");

        verify(clienteRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el cliente no existe")
    void debeLanzarExcepcionClienteInexistente() {

        // Arrange
        when(clienteRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act y Assert
        assertThatThrownBy(
                () -> clienteService.obtenerPorId(999L)
        )
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("999");

        verify(clienteRepository).findById(999L);
    }

    @Test
    @DisplayName("Debe actualizar la información del cliente")
    void debeActualizarCliente() {

        // Arrange
        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ClienteResponse response =
                clienteService.actualizar(1L, request);

        // Assert
        assertThat(response.id()).isEqualTo(1L);

        assertThat(response.direccion())
                .isEqualTo("Av. Reforma 120");

        assertThat(response.telefono())
                .isEqualTo("5511122233");

        assertThat(response.activo()).isTrue();

        verify(clienteRepository).save(cliente);
    }

    @Test
    @DisplayName("No debe actualizar un cliente inexistente")
    void noDebeActualizarClienteInexistente() {

        // Arrange
        when(clienteRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act y Assert
        assertThatThrownBy(
                () -> clienteService.actualizar(999L, request)
        ).isInstanceOf(RecursoNoEncontradoException.class);

        verify(clienteRepository, never())
                .save(any(Cliente.class));
    }

    @Test
    @DisplayName("Debe desactivar un cliente sin eliminarlo")
    void debeDesactivarCliente() {

        // Arrange
        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ClienteResponse response =
                clienteService.desactivar(1L);

        // Assert
        assertThat(response.activo()).isFalse();

        verify(clienteRepository).save(cliente);

        verify(clienteRepository, never())
                .delete(any(Cliente.class));

        verify(clienteRepository, never())
                .deleteById(anyLong());
    }

    @Test
    @DisplayName("Debe reactivar un cliente inactivo")
    void debeActivarCliente() {

        // Arrange
        cliente.setActivo(false);

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ClienteResponse response =
                clienteService.activar(1L);

        // Assert
        assertThat(response.activo()).isTrue();

        verify(clienteRepository).save(cliente);
    }

    @Test
    @DisplayName("Debe listar clientes con paginación")
    void debeListarClientes() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        when(clienteRepository.buscarClientes(
                "",
                true,
                pageable
        )).thenReturn(
                new PageImpl<>(
                        List.of(cliente),
                        pageable,
                        1
                )
        );

        // Act
        PageResponse<ClienteResponse> response =
                clienteService.listar("", true, pageable);

        // Assert
        assertThat(response.contenido()).hasSize(1);

        assertThat(response.totalElementos()).isEqualTo(1);

        assertThat(response.totalPaginas()).isEqualTo(1);

        assertThat(response.pagina()).isZero();

        assertThat(response.primera()).isTrue();

        assertThat(response.ultima()).isTrue();
    }

    @Test
    @DisplayName("Debe limpiar espacios del filtro de búsqueda")
    void debeBuscarClientes() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        when(clienteRepository.buscarClientes(
                "Carlos",
                true,
                pageable
        )).thenReturn(
                new PageImpl<>(
                        List.of(cliente),
                        pageable,
                        1
                )
        );

        // Act
        PageResponse<ClienteResponse> response =
                clienteService.listar(
                        " Carlos ",
                        true,
                        pageable
                );

        // Assert
        assertThat(response.contenido()).hasSize(1);

        verify(clienteRepository).buscarClientes(
                "Carlos",
                true,
                pageable
        );
    }

    @Test
    @DisplayName("Debe aceptar una búsqueda nula")
    void debeAceptarBusquedaNula() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        when(clienteRepository.buscarClientes(
                "",
                null,
                pageable
        )).thenReturn(
                new PageImpl<>(List.of(), pageable, 0)
        );

        // Act
        PageResponse<ClienteResponse> response =
                clienteService.listar(null, null, pageable);

        // Assert
        assertThat(response.contenido()).isEmpty();

        assertThat(response.totalElementos()).isZero();
    }
}