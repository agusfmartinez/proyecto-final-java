package com.proyectofinal.api_empleados.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.proyectofinal.api_empleados.dto.LicenciaRequest;
import com.proyectofinal.api_empleados.dto.LicenciaResponse;
import com.proyectofinal.api_empleados.exception.LicenciaNoEncontradaException;
import com.proyectofinal.api_empleados.exception.LicenciaSuperpuestaException;
import com.proyectofinal.api_empleados.model.Empleado;
import com.proyectofinal.api_empleados.model.Licencia;
import com.proyectofinal.api_empleados.repository.LicenciaRepository;
import com.proyectofinal.api_empleados.util.Validador;

@Service
public class LicenciaService {

    private final LicenciaRepository licenciaRepository;
    // Se reusa EmpleadoService: su obtenerPorId ya lanza el 404 si no existe
    private final EmpleadoService empleadoService;

    public LicenciaService(LicenciaRepository licenciaRepository, EmpleadoService empleadoService) {
        this.licenciaRepository = licenciaRepository;
        this.empleadoService = empleadoService;
    }

    public List<LicenciaResponse> listarTodas() {
        return licenciaRepository.findAll().stream()
                .map(LicenciaResponse::new)
                .toList();
    }

    public LicenciaResponse obtenerPorId(int id) {
        Licencia licencia = licenciaRepository.findById(id)
                .orElseThrow(() -> new LicenciaNoEncontradaException(id));
        return new LicenciaResponse(licencia);
    }

    public List<LicenciaResponse> listarPorEmpleado(int empleadoId) {
        // Si el empleado no existe: 404 (y no una lista vacía, que confundiría)
        empleadoService.obtenerPorId(empleadoId);

        return licenciaRepository.findByEmpleadoId(empleadoId).stream()
                .map(LicenciaResponse::new)
                .toList();
    }

    public LicenciaResponse crear(LicenciaRequest request) {
        // 1) Datos completos y fechas en orden: 400
        Validador.validarLicencia(request);

        // 2) El empleado tiene que existir: 404
        Empleado empleado = empleadoService.obtenerPorId(request.getEmpleadoId());

        // 3) No puede superponerse con otra licencia del mismo empleado: 409
        boolean superpuesta = licenciaRepository
                .existsByEmpleadoIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
                        empleado.getId(), request.getFechaHasta(), request.getFechaDesde());
        if (superpuesta) {
            throw new LicenciaSuperpuestaException("El empleado " + empleado.getNombreCompleto()
                    + " ya tiene una licencia que se superpone con esas fechas.");
        }

        // 4) Guardar
        Licencia licencia = new Licencia();
        licencia.setEmpleado(empleado);
        licencia.setTipo(request.getTipo());
        licencia.setFechaDesde(request.getFechaDesde());
        licencia.setFechaHasta(request.getFechaHasta());
        licencia.setMotivo(request.getMotivo());

        return new LicenciaResponse(licenciaRepository.save(licencia));
    }
}
