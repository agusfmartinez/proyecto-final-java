package com.proyectofinal.api_empleados.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyectofinal.api_empleados.dto.AuthRequest;
import com.proyectofinal.api_empleados.dto.LoginResponse;
import com.proyectofinal.api_empleados.model.Usuario;
import com.proyectofinal.api_empleados.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /auth/register: 201 (o 400 / 409)
    // No se devuelve la entidad: tiene el hash de la contraseña.
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registrar(@RequestBody AuthRequest request) {
        Usuario usuario = authService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensaje", "Usuario registrado.",
                "email", usuario.getEmail(),
                "rol", usuario.getRol().name()));
    }

    // POST /auth/login: 200 con el token (o 400 / 401)
    @PostMapping("/login")
    public LoginResponse login(@RequestBody AuthRequest request) {
        return authService.login(request);
    }
}
