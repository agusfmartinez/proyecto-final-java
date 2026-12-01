package com.proyectofinal.api_empleados.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Atrapa las excepciones que salen de cualquier controller
// y las convierte en una respuesta JSON con el código HTTP correcto.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Datos inválidos (lo lanza el Validador): 400
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarDatosInvalidos(IllegalArgumentException e) {
        return armarRespuesta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // El rol que mandó el cliente no existe: es un dato mal enviado, 400
    @ExceptionHandler(RolNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> manejarRolNoEncontrado(RolNoEncontradoException e) {
        return armarRespuesta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // El empleado pedido por ID no existe: 404
    @ExceptionHandler(EmpleadoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> manejarEmpleadoNoEncontrado(EmpleadoNoEncontradoException e) {
        return armarRespuesta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // Legajo o CUIL repetido: 409
    @ExceptionHandler(EmpleadoDuplicadoException.class)
    public ResponseEntity<Map<String, String>> manejarEmpleadoDuplicado(EmpleadoDuplicadoException e) {
        return armarRespuesta(HttpStatus.CONFLICT, e.getMessage());
    }

    // El empleado tiene licencias y no se puede borrar: 409
    @ExceptionHandler(EmpleadoEnUsoException.class)
    public ResponseEntity<Map<String, String>> manejarEmpleadoEnUso(EmpleadoEnUsoException e) {
        return armarRespuesta(HttpStatus.CONFLICT, e.getMessage());
    }

    // La licencia pedida por ID no existe: 404
    @ExceptionHandler(LicenciaNoEncontradaException.class)
    public ResponseEntity<Map<String, String>> manejarLicenciaNoEncontrada(LicenciaNoEncontradaException e) {
        return armarRespuesta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // La licencia choca con otra del mismo empleado: 409
    @ExceptionHandler(LicenciaSuperpuestaException.class)
    public ResponseEntity<Map<String, String>> manejarLicenciaSuperpuesta(LicenciaSuperpuestaException e) {
        return armarRespuesta(HttpStatus.CONFLICT, e.getMessage());
    }

    // Email ya registrado: 409
    @ExceptionHandler(UsuarioDuplicadoException.class)
    public ResponseEntity<Map<String, String>> manejarUsuarioDuplicado(UsuarioDuplicadoException e) {
        return armarRespuesta(HttpStatus.CONFLICT, e.getMessage());
    }

    // Login con email o contraseña incorrectos: 401
    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<Map<String, String>> manejarCredencialesInvalidas(CredencialesInvalidasException e) {
        return armarRespuesta(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    // El JSON no se pudo convertir: tipo de licencia inexistente, fecha con
    // formato inválido, texto donde va un número, etc. Spring ya respondía 400,
    // pero con su propio formato; así queda igual que el resto: {"error": ...}
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> manejarJsonInvalido(HttpMessageNotReadableException e) {
        return armarRespuesta(HttpStatus.BAD_REQUEST,
                "El cuerpo del pedido tiene un formato inválido. Revisar tipos, fechas (AAAA-MM-DD) y números.");
    }

    private ResponseEntity<Map<String, String>> armarRespuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("error", mensaje));
    }
}
