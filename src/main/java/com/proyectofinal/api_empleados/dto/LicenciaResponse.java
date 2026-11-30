package com.proyectofinal.api_empleados.dto;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.proyectofinal.api_empleados.model.Licencia;
import com.proyectofinal.api_empleados.model.TipoLicencia;

// Licencia tal como la devuelve la API: datos planos del empleado
// (sin anidar el objeto Empleado completo) y la cantidad de días.
public class LicenciaResponse {

    private int id;
    private int empleadoId;
    private String empleado;
    private TipoLicencia tipo;
    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private long dias;
    private String motivo;

    public LicenciaResponse(Licencia licencia) {
        this.id = licencia.getId();
        this.empleadoId = licencia.getEmpleado().getId();
        this.empleado = licencia.getEmpleado().getNombreCompleto();
        this.tipo = licencia.getTipo();
        this.fechaDesde = licencia.getFechaDesde();
        this.fechaHasta = licencia.getFechaHasta();
        // +1 porque se cuentan los dos extremos: del 1 al 1 es 1 día
        this.dias = ChronoUnit.DAYS.between(fechaDesde, fechaHasta) + 1;
        this.motivo = licencia.getMotivo();
    }

    public int getId() {
        return id;
    }

    public int getEmpleadoId() {
        return empleadoId;
    }

    public String getEmpleado() {
        return empleado;
    }

    public TipoLicencia getTipo() {
        return tipo;
    }

    public LocalDate getFechaDesde() {
        return fechaDesde;
    }

    public LocalDate getFechaHasta() {
        return fechaHasta;
    }

    public long getDias() {
        return dias;
    }

    public String getMotivo() {
        return motivo;
    }
}
