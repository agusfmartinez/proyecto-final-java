package com.proyectofinal.api_empleados.config;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF protege formularios con sesión/cookies; una API con JWT no los usa
                .csrf(csrf -> csrf.disable())
                // Usa la configuración de CorsConfig (Live Server en el puerto 5500)
                .cors(Customizer.withDefaults())
                // Sin sesiones: cada pedido se identifica solo con su token
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Reglas de acceso. Se evalúan EN ORDEN: gana la primera que coincide.
                .authorizeHttpRequests(auth -> auth
                        // Registro y login: públicos
                        .requestMatchers("/auth/**").permitAll()
                        // Las licencias de un empleado piden login. Va antes que la regla
                        // de abajo porque esa ruta también empieza con /empleados/
                        .requestMatchers(HttpMethod.GET, "/empleados/*/licencias").authenticated()
                        // Consultar empleados y roles: público
                        .requestMatchers(HttpMethod.GET, "/empleados/**", "/roles/**").permitAll()
                        // Crear, editar y borrar empleados: solo ADMIN
                        .requestMatchers(HttpMethod.POST, "/empleados/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/empleados/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/empleados/**").hasRole("ADMIN")
                        // Licencias: cualquier usuario logueado
                        .requestMatchers("/licencias/**").authenticated()
                        // Página de error de Spring (ej: 404 de una ruta que no existe)
                        .requestMatchers("/error").permitAll()
                        // Todo lo demás: logueado
                        .anyRequest().authenticated())

                // Respuestas de error en el mismo formato JSON que el resto de la API
                .exceptionHandling(errores -> errores
                        // Sin token, o token inválido/vencido: 401
                        .authenticationEntryPoint((request, response, e) ->
                                escribirError(response, HttpServletResponse.SC_UNAUTHORIZED,
                                        "Hay que iniciar sesión (token ausente, inválido o vencido)."))
                        // Con token válido pero sin el rol necesario: 403
                        .accessDeniedHandler((request, response, e) ->
                                escribirError(response, HttpServletResponse.SC_FORBIDDEN,
                                        "No tenés permiso para realizar esta acción.")))

                // Nuestro filtro corre antes que el filtro de login estándar de Spring
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Convierte contraseñas en hash BCrypt y después permite compararlas
    // (passwordEncoder.matches) sin saber nunca la original.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Estos errores ocurren en los filtros, antes de llegar a los controllers,
    // así que GlobalExceptionHandler no los ve: el JSON se escribe a mano.
    private void escribirError(HttpServletResponse response, int estado, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\": \"" + mensaje + "\"}");
    }
}
