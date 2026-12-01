package com.proyectofinal.api_empleados.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.proyectofinal.api_empleados.model.Usuario;
import com.proyectofinal.api_empleados.repository.UsuarioRepository;

// Le explica a Spring Security cómo buscar un usuario nuestro
// y lo convierte al formato que Security entiende (UserDetails).
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));

        // roles("ADMIN") se guarda como la autoridad "ROLE_ADMIN":
        // es lo que después revisa hasRole("ADMIN") en SecurityConfig
        return User.withUsername(usuario.getEmail())
                .password(usuario.getPassword())
                .roles(usuario.getRol().name())
                .build();
    }
}
