package com.proyectofinal.api_empleados.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.proyectofinal.api_empleados.dto.AuthRequest;
import com.proyectofinal.api_empleados.dto.LoginResponse;
import com.proyectofinal.api_empleados.exception.CredencialesInvalidasException;
import com.proyectofinal.api_empleados.exception.UsuarioDuplicadoException;
import com.proyectofinal.api_empleados.model.RolUsuario;
import com.proyectofinal.api_empleados.model.Usuario;
import com.proyectofinal.api_empleados.repository.UsuarioRepository;
import com.proyectofinal.api_empleados.util.Validador;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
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

    public LoginResponse login(AuthRequest request) {
        // 1) Los dos datos tienen que venir: 400
        if (request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Hay que indicar el email y la contraseña.");
        }

        // 2) Buscar el usuario: si no existe, 401
        String email = request.getEmail().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(CredencialesInvalidasException::new);

        // 3) Comparar la contraseña con el hash guardado: si no coincide, 401
        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new CredencialesInvalidasException();
        }

        // 4) Todo bien: se entrega el token (y el rol, para que el front
        //    sepa qué botones mostrar)
        String token = jwtService.generarToken(usuario);
        return new LoginResponse(token, usuario.getEmail(), usuario.getRol().name());
    }
}
