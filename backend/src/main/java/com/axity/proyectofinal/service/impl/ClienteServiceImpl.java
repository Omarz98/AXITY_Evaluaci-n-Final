package com.axity.proyectofinal.service.impl;

import com.axity.proyectofinal.dto.request.ClienteRequest;
import com.axity.proyectofinal.dto.response.ClienteResponse;
import com.axity.proyectofinal.dto.response.PageResponse;

import com.axity.proyectofinal.entity.Cliente;
import com.axity.proyectofinal.exception.RecursoNoEncontradoException;
import com.axity.proyectofinal.mapper.ClienteMapper;
import com.axity.proyectofinal.repository.ClienteRepository;
import com.axity.proyectofinal.service.ClienteService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    private final ClienteMapper clienteMapper;

    @Override
    public PageResponse<ClienteResponse> listar(
            String busqueda,
            Boolean activo,
            Pageable pageable
    ) {

        String filtro = busqueda == null
                ? ""
                : busqueda.trim();

        Page<ClienteResponse> resultado =
                clienteRepository.buscarClientes(
                        filtro,
                        activo,
                        pageable
                ).map(clienteMapper::toResponse);

        return PageResponse.from(resultado);
    }

    @Override
    public ClienteResponse obtenerPorId(Long id) {

        Cliente cliente = buscarCliente(id);

        return clienteMapper.toResponse(cliente);
    }

    @Override
    @Transactional
    public ClienteResponse crear(ClienteRequest request) {

        Cliente cliente =
                clienteMapper.toEntity(request);

        Cliente clienteGuardado =
                clienteRepository.save(cliente);

        return clienteMapper.toResponse(
                clienteGuardado
        );
    }

    @Override
    @Transactional
    public ClienteResponse actualizar(
            Long id,
            ClienteRequest request
    ) {

        Cliente cliente = buscarCliente(id);

        clienteMapper.actualizarEntidad(
                cliente,
                request
        );

        Cliente clienteActualizado =
                clienteRepository.save(cliente);

        return clienteMapper.toResponse(
                clienteActualizado
        );
    }

    @Override
    @Transactional
    public ClienteResponse desactivar(Long id) {

        Cliente cliente = buscarCliente(id);

        cliente.setActivo(false);

        return clienteMapper.toResponse(
                clienteRepository.save(cliente)
        );
    }

    @Override
    @Transactional
    public ClienteResponse activar(Long id) {

        Cliente cliente = buscarCliente(id);

        cliente.setActivo(true);

        return clienteMapper.toResponse(
                clienteRepository.save(cliente)
        );
    }

    private Cliente buscarCliente(Long id) {

        return clienteRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No existe un cliente con ID: " + id
                        )
                );
    }
}