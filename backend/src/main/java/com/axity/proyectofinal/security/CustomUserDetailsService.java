package com.axity.proyectofinal.security;

import com.axity.proyectofinal.entity.Empleado;
import com.axity.proyectofinal.repository.EmpleadoRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
        implements UserDetailsService {

    private final EmpleadoRepository empleadoRepository;

    @Override
    public UserDetails loadUserByUsername(
            String numeroEmpleado
    ) throws UsernameNotFoundException {

        Empleado empleado = empleadoRepository
                .findByNumeroEmpleado(numeroEmpleado)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Empleado no encontrado"
                        )
                );

        return User.builder()
                .username(empleado.getNumeroEmpleado())
                .password(empleado.getPasswordHash())
                .roles(empleado.getRol().name())
                .disabled(
                        !Boolean.TRUE.equals(
                                empleado.getActivo()
                        )
                )
                .build();
    }
}
