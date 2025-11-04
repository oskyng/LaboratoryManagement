package org.example.laboratorymanagement.laboratory.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.laboratory.service.LaboratoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/laboratory")
public class LaboratoryController {
    private final LaboratoryService laboratoryService;

    public LaboratoryController(LaboratoryService laboratoryService) {
        this.laboratoryService = laboratoryService;
    }

    @GetMapping
    public ResponseEntity<?> getAllLaboratory() {
        log.info("[GET] Listar laboratorios");
        return ResponseEntity.ok(laboratoryService.findAll());
    }

    @PostMapping
    public ResponseEntity<?> createLaboratory(@Valid @RequestBody Laboratory lab) {
        log.info("[POST] Crear laboratorio: {}", lab.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(laboratoryService.createLaboratory(lab));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLaboratory(@PathVariable Long id, @Valid @RequestBody Laboratory lab) {
        log.info("[PUT] Actualizar laboratorio: {}", lab.getName());
        return ResponseEntity.ok(laboratoryService.updateLaboratory(id, lab));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLaboratory(@PathVariable Long id) {
        log.info("[DELETE] Eliminar laboratorio: {}", id);
        laboratoryService.deleteLaboratory(id);
        return ResponseEntity.ok("Laboratorio eliminado");
    }
}
