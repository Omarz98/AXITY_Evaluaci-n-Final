package com.axity.proyectofinal.mapper;

import com.axity.proyectofinal.dto.request.VehiculoRequest;
import com.axity.proyectofinal.dto.response.CategoriaResponse;
import com.axity.proyectofinal.dto.response.VehiculoResponse;

import com.axity.proyectofinal.entity.Categoria;
import com.axity.proyectofinal.entity.Vehiculo;
import com.axity.proyectofinal.enums.EstadoVehiculo;

import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class VehiculoMapper {

    public Vehiculo toEntity(
            VehiculoRequest request,
            Categoria categoria
    ) {

        return Vehiculo.builder()
                .categoria(categoria)
                .marca(request.marca().trim())
                .modelo(request.modelo().trim())
                .anio(request.anio())
                .placa(normalizarPlaca(request.placa()))
                .tarifaDiaria(request.tarifaDiaria())
                .estado(EstadoVehiculo.DISPONIBLE)
                .condicionActual(
                        request.condicionActual().trim()
                )
                .build();
    }

    public VehiculoResponse toResponse(Vehiculo vehiculo) {

        Categoria categoria = vehiculo.getCategoria();

        CategoriaResponse categoriaResponse =
                new CategoriaResponse(
                        categoria.getId(),
                        categoria.getNombre(),
                        categoria.getDescripcion(),
                        categoria.getActivo()
                );

        return new VehiculoResponse(
                vehiculo.getId(),
                categoriaResponse,
                vehiculo.getMarca(),
                vehiculo.getModelo(),
                vehiculo.getAnio(),
                vehiculo.getPlaca(),
                vehiculo.getTarifaDiaria(),
                vehiculo.getEstado(),
                vehiculo.getCondicionActual(),
                vehiculo.getFechaCreacion()
        );
    }

    public void actualizarEntidad(
            Vehiculo vehiculo,
            VehiculoRequest request,
            Categoria categoria
    ) {

        vehiculo.setCategoria(categoria);

        vehiculo.setMarca(request.marca().trim());

        vehiculo.setModelo(request.modelo().trim());

        vehiculo.setAnio(request.anio());

        vehiculo.setPlaca(
                normalizarPlaca(request.placa())
        );

        vehiculo.setTarifaDiaria(
                request.tarifaDiaria()
        );

        vehiculo.setCondicionActual(
                request.condicionActual().trim()
        );
    }

    public String normalizarPlaca(String placa) {

        return placa.trim()
                .toUpperCase(Locale.ROOT);
    }
}