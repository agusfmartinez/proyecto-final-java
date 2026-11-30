package com.proyectofinal.api_empleados.exception;

// El empleado no se puede borrar porque otros datos dependen de él (licencias)
public class EmpleadoEnUsoException extends RuntimeException {

    public EmpleadoEnUsoException(String mensaje) {
        super(mensaje);
    }
}
