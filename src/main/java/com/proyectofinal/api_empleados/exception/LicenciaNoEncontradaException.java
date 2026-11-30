package com.proyectofinal.api_empleados.exception;

public class LicenciaNoEncontradaException extends RuntimeException {

    public LicenciaNoEncontradaException(int id) {
        super("No se encontró ninguna licencia con ID: " + id);
    }
}
