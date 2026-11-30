package com.proyectofinal.api_empleados.dto;

import java.time.LocalDate;

import com.proyectofinal.api_empleados.model.TipoLicencia;

// Cuerpo del POST /licencias:
// { "empleadoId": 1, "tipo": "VACACIONES", "fechaDesde": "2026-12-01",
//   "fechaHasta": "2026-12-15", "motivo": "Vacaciones de verano" }
public class LicenciaRequest {

    // Integer (y no int) para poder detectar si no vino en el JSON (null)
    private Integer empleadoId;
    private TipoLicencia tipo;
    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private String motivo;

    // Constructor vacío y setters: los necesita Jackson para convertir el JSON
    public LicenciaRequest() {
    }

    public Integer getEmpleadoId() {
        return empleadoId;
    }

    public void setEmpleadoId(Integer empleadoId) {
        this.empleadoId = empleadoId;
    }

    public TipoLicencia getTipo() {
        return tipo;
    }

    public void setTipo(TipoLicencia tipo) {
        this.tipo = tipo;
    }

    public LocalDate getFechaDesde() {
        return fechaDesde;
    }

    public void setFechaDesde(LocalDate fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    public LocalDate getFechaHasta() {
        return fechaHasta;
    }

    public void setFechaHasta(LocalDate fechaHasta) {
        this.fechaHasta = fechaHasta;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
