package com.proyectofinal.api_empleados.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.proyectofinal.api_empleados.dto.AuthRequest;
import com.proyectofinal.api_empleados.exception.UsuarioDuplicadoException;
import com.proyectofinal.api_empleados.model.RolUsuario;
import com.proyectofinal.api_empleados.model.Usuario;
import com.proyectofinal.api_empleados.repository.UsuarioRepository;
import com.proyectofinal.api_empleados.util.Validador;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrar(AuthRequest request) {
        // 1) Email con formato válido y contraseña de 6+ caracteres: 400
        Validador.validarCredenciales(request);

        // Se guarda en minúsculas y sin espacios: "Ana@Mail.com " y "ana@mail.com" son el mismo
        String email = request.getEmail().trim().toLowerCase();

        // 2) Email repetido: 409
        if (usuarioRepository.existsByEmail(email)) {
            throw new UsuarioDuplicadoException(email);
        }

        // 3) Se guarda el HASH de la contraseña. El rol siempre es USER:
        //    nadie puede registrarse como ADMIN desde la API.
        String hash = passwordEncoder.encode(request.getPassword());
        Usuario usuario = new Usuario(email, hash, RolUsuario.USER);

        return usuarioRepository.save(usuario);
    }
}
