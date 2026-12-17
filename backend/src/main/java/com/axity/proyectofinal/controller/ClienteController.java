package com.axity.proyectofinal.controller;

import com.axity.proyectofinal.dto.request.ClienteRequest;
import com.axity.proyectofinal.dto.response.ClienteResponse;
import com.axity.proyectofinal.dto.response.PageResponse;
import com.axity.proyectofinal.service.ClienteService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    public ResponseEntity<PageResponse<ClienteResponse>> listar(

            @RequestParam(defaultValue = "")
            String busqueda,

            @RequestParam(required = false)
            Boolean activo,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "La página no puede ser negativa")
            int pagina,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "El tamaño mínimo es 1")
            @Max(value = 100, message = "El tamaño máximo es 100")
            int tamanio

    ) {

        Pageable pageable = PageRequest.of(
                pagina,
                tamanio,
                Sort.by(
                        Sort.Direction.DESC,
                        "fechaCreacion",
                        "id"
                )
        );

        return ResponseEntity.ok(
                clienteService.listar(
                        busqueda,
                        activo,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> obtenerPorId(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                clienteService.obtenerPorId(id)
        );
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> crear(
            @Valid @RequestBody ClienteRequest request
    ) {

        ClienteResponse cliente =
                clienteService.crear(request);

        URI location = URI.create(
                "/api/clientes/" + cliente.id()
        );

        return ResponseEntity
                .created(location)
                .body(cliente);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ClienteRequest request
    ) {

        return ResponseEntity.ok(
                clienteService.actualizar(id, request)
        );
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ClienteResponse> desactivar(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                clienteService.desactivar(id)
        );
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<ClienteResponse> activar(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                clienteService.activar(id)
        );
    }
}