package org.example.laboratorymanagement.analysis.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.analysis.dto.AnalysisResultRequest;
import org.example.laboratorymanagement.analysis.model.AnalysisResult;
import org.example.laboratorymanagement.analysis.service.AnalysisResultService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/analysis-results")
public class AnalysisResultController {

    private final AnalysisResultService service;

    public AnalysisResultController(AnalysisResultService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AnalysisResult> create(@Valid @RequestBody AnalysisResultRequest request) {
        log.info("[POST] Crear resultado de análisis '{}' para user {} en lab {}", request.getTestName(), request.getUserId(), request.getLaboratoryId());
        AnalysisResult payload = new AnalysisResult();
        payload.setTestName(request.getTestName());
        payload.setResultValue(request.getResultValue());
        payload.setUnits(request.getUnits());
        payload.setStatus(request.getStatus());
        payload.setAttachmentUrl(request.getAttachmentUrl());
        payload.setObservations(request.getObservations());

        AnalysisResult created = service.create(payload, request.getUserId(), request.getLaboratoryId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<AnalysisResult>> listAll() {
        log.info("[GET] Listar resultados de análisis");
        return ResponseEntity.ok(service.listAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnalysisResult> findById(@PathVariable Long id) {
        log.info("[GET] Obtener resultado de análisis ID: {}", id);
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<AnalysisResult>> listByUser(@PathVariable Long userId) {
        log.info("[GET] Listar resultados por usuario {}", userId);
        return ResponseEntity.ok(service.listByUser(userId));
    }

    @GetMapping("/by-lab/{labId}")
    public ResponseEntity<List<AnalysisResult>> listByLaboratory(@PathVariable Long labId) {
        log.info("[GET] Listar resultados por laboratorio {}", labId);
        return ResponseEntity.ok(service.listByLaboratory(labId));
    }

    @GetMapping("/by-date")
    public ResponseEntity<List<AnalysisResult>> listByDateRange(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        log.info("[GET] Listar resultados entre {} y {}", from, to);
        return ResponseEntity.ok(service.listByDateRange(from, to));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnalysisResult> update(@PathVariable Long id, @Valid @RequestBody AnalysisResult request) {
        log.info("[PUT] Actualizar resultado de análisis ID: {}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("[DELETE] Eliminar resultado de análisis ID: {}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
