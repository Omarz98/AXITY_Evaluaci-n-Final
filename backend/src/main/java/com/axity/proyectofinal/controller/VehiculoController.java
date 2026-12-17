package com.axity.proyectofinal.controller;

import com.axity.proyectofinal.dto.request.VehiculoRequest;
import com.axity.proyectofinal.dto.request.VehiculoEstadoRequest;

import com.axity.proyectofinal.dto.response.PageResponse;
import com.axity.proyectofinal.dto.response.VehiculoResponse;

import com.axity.proyectofinal.enums.EstadoVehiculo;
import com.axity.proyectofinal.service.VehiculoService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/vehiculos")
@RequiredArgsConstructor
public class VehiculoController {

    private final VehiculoService vehiculoService;

    @GetMapping
    public ResponseEntity<PageResponse<VehiculoResponse>> listar(

            @RequestParam(defaultValue = "")
            String busqueda,

            @RequestParam(required = false)
            EstadoVehiculo estado,

            @RequestParam(required = false)
            Long categoriaId,

            @RequestParam(defaultValue = "0")
            @Min(0)
            int pagina,

            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int tamanio

    ) {

        Pageable pageable = crearPageable(
                pagina,
                tamanio
        );

        return ResponseEntity.ok(
                vehiculoService.listar(
                        busqueda,
                        estado,
                        categoriaId,
                        pageable
                )
        );
    }

    @GetMapping("/disponibles")
    public ResponseEntity<PageResponse<VehiculoResponse>>
    listarDisponibles(

            @RequestParam(defaultValue = "")
            String busqueda,

            @RequestParam(required = false)
            Long categoriaId,

            @RequestParam(defaultValue = "0")
            @Min(0)
            int pagina,

            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int tamanio

    ) {

        return ResponseEntity.ok(
                vehiculoService.listar(
                        busqueda,
                        EstadoVehiculo.DISPONIBLE,
                        categoriaId,
                        crearPageable(pagina, tamanio)
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehiculoResponse> obtenerPorId(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                vehiculoService.obtenerPorId(id)
        );
    }

    @PostMapping
    public ResponseEntity<VehiculoResponse> crear(
            @Valid @RequestBody VehiculoRequest request
    ) {

        VehiculoResponse vehiculo =
                vehiculoService.crear(request);

        URI location = URI.create(
                "/api/vehiculos/" + vehiculo.id()
        );

        return ResponseEntity
                .created(location)
                .body(vehiculo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehiculoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody VehiculoRequest request
    ) {

        return ResponseEntity.ok(
                vehiculoService.actualizar(id, request)
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<VehiculoResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody VehiculoEstadoRequest request
    ) {

        return ResponseEntity.ok(
                vehiculoService.cambiarEstado(id, request)
        );
    }

    private Pageable crearPageable(
            int pagina,
            int tamanio
    ) {

        return PageRequest.of(
                pagina,
                tamanio,
                Sort.by(
                        Sort.Direction.DESC,
                        "fechaCreacion",
                        "id"
                )
        );
    }
}