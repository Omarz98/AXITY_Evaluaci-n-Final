package com.axity.proyectofinal.controller;

import com.axity.proyectofinal.dto.request.LoginRequest;
import com.axity.proyectofinal.dto.response.EmpleadoResponse;
import com.axity.proyectofinal.dto.response.LoginResponse;
import com.axity.proyectofinal.service.AuthService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<EmpleadoResponse> obtenerPerfil(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                authService.obtenerEmpleado(
                        authentication.getName()
                )
        );
    }
}
