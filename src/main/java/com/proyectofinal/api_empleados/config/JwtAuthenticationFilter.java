package com.proyectofinal.api_empleados.config;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.proyectofinal.api_empleados.service.JwtService;
import com.proyectofinal.api_empleados.service.UsuarioDetailsService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Corre una vez por cada pedido, ANTES de llegar al controller.
// Si trae un token válido, deja anotado quién es el usuario.
// Si no trae token (o es inválido) no hace nada: después las reglas
// de SecurityConfig deciden si la ruta era pública o no (401).
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioDetailsService usuarioDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UsuarioDetailsService usuarioDetailsService) {
        this.jwtService = jwtService;
        this.usuarioDetailsService = usuarioDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Header esperado: "Authorization: Bearer eyJhbGciOi..."
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);   // saca "Bearer "

            try {
                String email = jwtService.extraerEmail(token);
                UserDetails usuario = usuarioDetailsService.loadUserByUsername(email);

                if (jwtService.esTokenValido(token, usuario)) {
                    // Se anota en el SecurityContext: "este pedido es de este usuario, con estos roles"
                    UsernamePasswordAuthenticationToken autenticacion =
                            new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(autenticacion);
                }
            } catch (JwtException | UsernameNotFoundException e) {
                // Token vencido, firma alterada, mal formado, o el usuario ya no existe:
                // el pedido sigue como anónimo.
            }
        }

        // Pasa al siguiente filtro (y al final, al controller)
        filterChain.doFilter(request, response);
    }
}
