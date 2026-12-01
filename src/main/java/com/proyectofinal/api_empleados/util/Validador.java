package com.proyectofinal.api_empleados.util;

import com.proyectofinal.api_empleados.dto.AuthRequest;
import com.proyectofinal.api_empleados.dto.LicenciaRequest;
import com.proyectofinal.api_empleados.model.Empleado;

public class Validador {

    public static void validarEmpleado(Empleado empleado) {
        validarLegajo(empleado.getLegajo());
        validarNombre(empleado.getNombre());
        validarApellido(empleado.getApellido());
        validarCuil(empleado.getCuil());
    }

    public static void validarLicencia(LicenciaRequest licencia) {
        if (licencia.getEmpleadoId() == null) {
            throw new IllegalArgumentException("Hay que indicar el empleado.");
        }
        if (licencia.getTipo() == null) {
            throw new IllegalArgumentException("Hay que indicar el tipo de licencia.");
        }
        if (licencia.getFechaDesde() == null || licencia.getFechaHasta() == null) {
            throw new IllegalArgumentException("Hay que indicar la fecha desde y la fecha hasta.");
        }
        if (licencia.getFechaHasta().isBefore(licencia.getFechaDesde())) {
            throw new IllegalArgumentException("La fecha hasta no puede ser anterior a la fecha desde.");
        }
    }

    public static void validarCredenciales(AuthRequest credenciales) {
        String email = credenciales.getEmail();
        // algo@algo.algo, sin espacios
        if (email == null || !email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("El email no tiene un formato válido.");
        }
        String password = credenciales.getPassword();
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
    }

    public static void validarLegajo(int legajo) {
        if (legajo <= 0) {
            throw new IllegalArgumentException("El legajo debe ser mayor a cero.");
        }
    }

    public static void validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
    }

    public static void validarApellido(String apellido) {
        if (apellido == null || apellido.isBlank()) {
            throw new IllegalArgumentException("El apellido no puede estar vacío.");
        }
    }

    public static void validarCuil(String cuil) {
        if (cuil == null || !cuil.matches("\\d{11}")) {
            throw new IllegalArgumentException("El CUIL debe tener 11 dígitos numéricos.");
        }
    }
}
