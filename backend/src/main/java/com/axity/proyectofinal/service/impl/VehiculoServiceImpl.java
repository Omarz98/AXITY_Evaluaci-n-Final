package com.axity.proyectofinal.service.impl;

import com.axity.proyectofinal.dto.request.VehiculoRequest;
import com.axity.proyectofinal.dto.request.VehiculoEstadoRequest;
import com.axity.proyectofinal.dto.response.PageResponse;
import com.axity.proyectofinal.dto.response.VehiculoResponse;

import com.axity.proyectofinal.entity.Categoria;
import com.axity.proyectofinal.entity.Vehiculo;

import com.axity.proyectofinal.enums.EstadoVehiculo;
import com.axity.proyectofinal.enums.EstadoRenta;

import com.axity.proyectofinal.exception.RecursoNoEncontradoException;
import com.axity.proyectofinal.exception.ReglaNegocioException;

import com.axity.proyectofinal.mapper.VehiculoMapper;

import com.axity.proyectofinal.repository.CategoriaRepository;
import com.axity.proyectofinal.repository.VehiculoRepository;
import com.axity.proyectofinal.repository.RentaRepository;

import com.axity.proyectofinal.service.VehiculoService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehiculoServiceImpl implements VehiculoService {

    private final VehiculoRepository vehiculoRepository;

    private final CategoriaRepository categoriaRepository;

    private final RentaRepository rentaRepository;

    private final VehiculoMapper vehiculoMapper;

    @Override
    public PageResponse<VehiculoResponse> listar(
            String busqueda,
            EstadoVehiculo estado,
            Long categoriaId,
            Pageable pageable
    ) {

        String filtro = busqueda == null
                ? ""
                : busqueda.trim();

        return PageResponse.from(
                vehiculoRepository.buscarVehiculos(
                        filtro,
                        estado,
                        categoriaId,
                        pageable
                ).map(vehiculoMapper::toResponse)
        );
    }

    @Override
    public VehiculoResponse obtenerPorId(Long id) {

        Vehiculo vehiculo = vehiculoRepository
                .findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No existe un vehículo con ID: " + id
                        )
                );

        return vehiculoMapper.toResponse(vehiculo);
    }

    @Override
    @Transactional
    public VehiculoResponse crear(VehiculoRequest request) {

        validarAnio(request.anio());

        Categoria categoria = buscarCategoriaActiva(
                request.categoriaId()
        );

        String placa = vehiculoMapper.normalizarPlaca(
                request.placa()
        );

        if (vehiculoRepository.existsByPlaca(placa)) {

            throw new ReglaNegocioException(
                    "Ya existe un vehículo con la placa: " + placa
            );
        }

        Vehiculo vehiculo = vehiculoMapper.toEntity(
                request,
                categoria
        );

        return vehiculoMapper.toResponse(
                vehiculoRepository.save(vehiculo)
        );
    }

    @Override
    @Transactional
    public VehiculoResponse actualizar(
            Long id,
            VehiculoRequest request
    ) {

        Vehiculo vehiculo = buscarConBloqueo(id);

        validarSinRentaActiva(vehiculo);

        validarAnio(request.anio());

        Categoria categoria = buscarCategoriaActiva(
                request.categoriaId()
        );

        String placa = vehiculoMapper.normalizarPlaca(
                request.placa()
        );

        if (vehiculoRepository.existsByPlacaAndIdNot(
                placa,
                id
        )) {

            throw new ReglaNegocioException(
                    "La placa ya pertenece a otro vehículo"
            );
        }

        vehiculoMapper.actualizarEntidad(
                vehiculo,
                request,
                categoria
        );

        return vehiculoMapper.toResponse(
                vehiculoRepository.save(vehiculo)
        );
    }

    @Override
    @Transactional
    public VehiculoResponse cambiarEstado(
            Long id,
            VehiculoEstadoRequest request
    ) {

        Vehiculo vehiculo = buscarConBloqueo(id);

        validarSinRentaActiva(vehiculo);

        if (request.estado() == EstadoVehiculo.RENTADO) {

            throw new ReglaNegocioException(
                    "El estado RENTADO solamente puede asignarse "
                            + "mediante una renta"
            );
        }

        vehiculo.setEstado(request.estado());

        vehiculo.setCondicionActual(
                request.condicionActual().trim()
        );

        return vehiculoMapper.toResponse(
                vehiculoRepository.save(vehiculo)
        );
    }

    private Vehiculo buscarConBloqueo(Long id) {

        return vehiculoRepository
                .buscarPorIdConBloqueo(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No existe un vehículo con ID: " + id
                        )
                );
    }

    private Categoria buscarCategoriaActiva(Long id) {

        Categoria categoria = categoriaRepository
                .findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No existe una categoría con ID: " + id
                        )
                );

        if (!Boolean.TRUE.equals(categoria.getActivo())) {

            throw new ReglaNegocioException(
                    "La categoría seleccionada está inactiva"
            );
        }

        return categoria;
    }

    private void validarAnio(Integer anio) {

        int anioMaximo = Year.now().getValue() + 1;

        if (anio < 1900 || anio > anioMaximo) {

            throw new ReglaNegocioException(
                    "El año del vehículo debe estar entre 1900 y "
                            + anioMaximo
            );
        }
    }

    private void validarSinRentaActiva(Vehiculo vehiculo) {

        boolean rentaActiva = rentaRepository
                .existsByVehiculo_IdAndEstado(
                        vehiculo.getId(),
                        EstadoRenta.ACTIVA
                );

        if (vehiculo.getEstado() == EstadoVehiculo.RENTADO
                || rentaActiva) {

            throw new ReglaNegocioException(
                    "No se puede modificar un vehículo "
                            + "que tiene una renta activa"
            );
        }
    }
}