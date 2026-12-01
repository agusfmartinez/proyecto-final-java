package com.proyectofinal.api_empleados.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.proyectofinal.api_empleados.model.Usuario;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// Crea (y en el próximo commit, lee y valida) los tokens JWT
@Service
public class JwtService {

    private final SecretKey clave;
    private final long duracionMs;

    // @Value lee las propiedades de application.properties
    public JwtService(@Value("${jwt.secret}") String secreto,
            @Value("${jwt.expiration}") long duracionMs) {
        // HMAC-SHA: la misma clave firma y verifica. Necesita 32+ bytes.
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracionMs = duracionMs;
    }

    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        Date vencimiento = new Date(ahora.getTime() + duracionMs);

        return Jwts.builder()
                .subject(usuario.getEmail())              // de quién es el token
                .claim("rol", usuario.getRol().name())     // dato extra: USER o ADMIN
                .issuedAt(ahora)                           // cuándo se creó
                .expiration(vencimiento)                   // hasta cuándo vale
                .signWith(clave)                           // firma: nadie puede modificarlo sin la clave
                .compact();                                // arma el texto final xxxxx.yyyyy.zzzzz
    }
}
