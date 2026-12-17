package com.axity.proyectofinal.controller;

import com.axity.proyectofinal.config.SecurityConfig;
import com.axity.proyectofinal.dto.request.ClienteRequest;
import com.axity.proyectofinal.dto.response.ClienteResponse;
import com.axity.proyectofinal.dto.response.PageResponse;
import com.axity.proyectofinal.exception.GlobalExceptionHandler;
import com.axity.proyectofinal.exception.RecursoNoEncontradoException;
import com.axity.proyectofinal.security.CustomUserDetailsService;
import com.axity.proyectofinal.service.ClienteService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.jwt;

import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
@Import({
        SecurityConfig.class,
        GlobalExceptionHandler.class
})
@TestPropertySource(properties = {
        "app.jwt.secret=AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8=",
        "app.jwt.issuer=rentcar-backend",
        "app.jwt.expiration=3600"
})
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private ClienteResponse clienteResponse;

    @BeforeEach
    void setUp() {

        clienteResponse = new ClienteResponse(
                1L,
                "Carlos Hernández",
                "Ciudad de México",
                LocalDate.of(1995, 8, 20),
                "5598765432",
                true,
                OffsetDateTime.now()
        );
    }

    @Test
    @DisplayName("GET clientes debe devolver 200")
    void debeListarClientes() throws Exception {

        PageResponse<ClienteResponse> pagina =
                new PageResponse<>(
                        List.of(clienteResponse),
                        0,
                        10,
                        1,
                        1,
                        true,
                        true
                );

        when(clienteService.listar(
                eq(""),
                isNull(),
                any(Pageable.class)
        )).thenReturn(pagina);

        mockMvc.perform(
                        get("/api/clientes")
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority(
                                                "ROLE_EMPLOYEE"
                                        )
                                ))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[0].id").value(1))
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.pagina").value(0));
    }

    @Test
    @DisplayName("GET cliente por ID debe devolver 200")
    void debeObtenerCliente() throws Exception {

        when(clienteService.obtenerPorId(1L))
                .thenReturn(clienteResponse);

        mockMvc.perform(
                        get("/api/clientes/1")
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority(
                                                "ROLE_EMPLOYEE"
                                        )
                                ))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombreCompleto")
                        .value("Carlos Hernández"));
    }

    @Test
    @DisplayName("POST cliente debe devolver 201")
    void debeCrearCliente() throws Exception {

        when(clienteService.crear(any(ClienteRequest.class)))
                .thenReturn(clienteResponse);

        String json = """
                {
                    "nombreCompleto": "Carlos Hernández",
                    "direccion": "Ciudad de México",
                    "fechaNacimiento": "1995-08-20",
                    "telefono": "5598765432"
                }
                """;

        mockMvc.perform(
                        post("/api/clientes")
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority(
                                                "ROLE_EMPLOYEE"
                                        )
                                ))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "/api/clientes/1"
                ))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    @DisplayName("POST cliente inválido debe devolver 400")
    void debeRechazarClienteInvalido() throws Exception {

        String json = """
                {
                    "nombreCompleto": "",
                    "direccion": "",
                    "fechaNacimiento": "2099-01-01",
                    "telefono": "abc"
                }
                """;

        mockMvc.perform(
                        post("/api/clientes")
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority(
                                                "ROLE_EMPLOYEE"
                                        )
                                ))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.nombreCompleto").exists())
                .andExpect(jsonPath("$.detalles.direccion").exists())
                .andExpect(jsonPath("$.detalles.fechaNacimiento").exists())
                .andExpect(jsonPath("$.detalles.telefono").exists());

        verifyNoInteractions(clienteService);
    }

    @Test
    @DisplayName("GET cliente inexistente debe devolver 404")
    void debeDevolver404() throws Exception {

        when(clienteService.obtenerPorId(999L))
                .thenThrow(
                        new RecursoNoEncontradoException(
                                "No existe un cliente con ID: 999"
                        )
                );

        mockMvc.perform(
                        get("/api/clientes/999")
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority(
                                                "ROLE_EMPLOYEE"
                                        )
                                ))
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("GET sin autenticación debe devolver 401")
    void debeRechazarAccesoSinToken() throws Exception {

        mockMvc.perform(
                        get("/api/clientes")
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(clienteService);
    }

    @Test
    @DisplayName("GET con rol incorrecto debe devolver 403")
    void debeRechazarRolIncorrecto() throws Exception {

        mockMvc.perform(
                        get("/api/clientes")
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority(
                                                "ROLE_OTRO"
                                        )
                                ))
                )
                .andExpect(status().isForbidden());

        verifyNoInteractions(clienteService);
    }

    @Test
    @DisplayName("PATCH desactivar debe devolver cliente inactivo")
    void debeDesactivarCliente() throws Exception {

        ClienteResponse inactivo = new ClienteResponse(
                1L,
                clienteResponse.nombreCompleto(),
                clienteResponse.direccion(),
                clienteResponse.fechaNacimiento(),
                clienteResponse.telefono(),
                false,
                clienteResponse.fechaCreacion()
        );

        when(clienteService.desactivar(1L))
                .thenReturn(inactivo);

        mockMvc.perform(
                        patch("/api/clientes/1/desactivar")
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority(
                                                "ROLE_EMPLOYEE"
                                        )
                                ))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }

    @Test
    @DisplayName("PATCH activar debe devolver cliente activo")
    void debeActivarCliente() throws Exception {

        when(clienteService.activar(1L))
                .thenReturn(clienteResponse);

        mockMvc.perform(
                        patch("/api/clientes/1/activar")
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority(
                                                "ROLE_EMPLOYEE"
                                        )
                                ))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    @DisplayName("GET con página negativa debe devolver 400")
    void debeRechazarPaginaNegativa() throws Exception {

        mockMvc.perform(
                        get("/api/clientes")
                                .param("pagina", "-1")
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority(
                                                "ROLE_EMPLOYEE"
                                        )
                                ))
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(clienteService);
    }
}