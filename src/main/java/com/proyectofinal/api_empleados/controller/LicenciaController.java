package com.proyectofinal.api_empleados.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyectofinal.api_empleados.dto.LicenciaRequest;
import com.proyectofinal.api_empleados.dto.LicenciaResponse;
import com.proyectofinal.api_empleados.service.LicenciaService;

@RestController
@RequestMapping("/licencias")
public class LicenciaController {

    private final LicenciaService licenciaService;

    public LicenciaController(LicenciaService licenciaService) {
        this.licenciaService = licenciaService;
    }

    @GetMapping
    public List<LicenciaResponse> listarTodas() {
        return licenciaService.listarTodas();
    }

    @GetMapping("/{id}")
    public LicenciaResponse obtenerPorId(@PathVariable int id) {
        return licenciaService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<LicenciaResponse> crear(@RequestBody LicenciaRequest request) {
        LicenciaResponse creada = licenciaService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }
}
