package com.proyectofinal.api_empleados.exception;

// Email o contraseña incorrectos en el login (401).
// Mismo mensaje para los dos casos: no se revela si el email existe.
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Email o contraseña incorrectos.");
    }
}
