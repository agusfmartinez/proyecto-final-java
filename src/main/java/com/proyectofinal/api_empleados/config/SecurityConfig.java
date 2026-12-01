package com.proyectofinal.api_empleados.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// TEMPORAL: al agregar Spring Security, por defecto se bloquean todos los
// endpoints. Mientras armamos registro y login, se deja todo abierto.
// Las reglas de acceso reales llegan junto con la validación del token.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF protege formularios con sesión/cookies; una API con JWT no los usa
                .csrf(csrf -> csrf.disable())
                // Usa la configuración de CorsConfig (Live Server en el puerto 5500)
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }

    // Convierte contraseñas en hash BCrypt y después permite compararlas
    // (passwordEncoder.matches) sin saber nunca la original.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
