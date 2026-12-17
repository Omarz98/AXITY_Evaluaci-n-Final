package com.axity.proyectofinal.service;

import com.axity.proyectofinal.dto.request.LoginRequest;
import com.axity.proyectofinal.dto.response.EmpleadoResponse;
import com.axity.proyectofinal.dto.response.LoginResponse;

import com.axity.proyectofinal.entity.Empleado;
import com.axity.proyectofinal.exception.RecursoNoEncontradoException;
import com.axity.proyectofinal.repository.EmpleadoRepository;
import com.axity.proyectofinal.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final EmpleadoRepository empleadoRepository;

    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.numeroEmpleado().trim(),
                                request.password()
                        )
                );

        EmpleadoResponse empleado =
                obtenerEmpleado(authentication.getName());

        String token =
                jwtService.generarToken(authentication);

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpiration(),
                empleado
        );
    }

    @Transactional(readOnly = true)
    public EmpleadoResponse obtenerEmpleado(
            String numeroEmpleado
    ) {

        Empleado empleado = empleadoRepository
                .findByNumeroEmpleado(numeroEmpleado)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Empleado no encontrado"
                        )
                );

        if (!Boolean.TRUE.equals(empleado.getActivo())) {

            throw new DisabledException(
                    "Empleado inactivo"
            );
        }

        return new EmpleadoResponse(
                empleado.getId(),
                empleado.getNumeroEmpleado(),
                empleado.getNombreCompleto(),
                empleado.getRol().name()
        );
    }
}