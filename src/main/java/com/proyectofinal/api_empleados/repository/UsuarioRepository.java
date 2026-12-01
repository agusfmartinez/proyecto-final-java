package com.proyectofinal.api_empleados.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyectofinal.api_empleados.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Para el login (y más adelante para validar el token)
    Optional<Usuario> findByEmail(String email);

    // Para no registrar dos veces el mismo email (409)
    boolean existsByEmail(String email);
}
