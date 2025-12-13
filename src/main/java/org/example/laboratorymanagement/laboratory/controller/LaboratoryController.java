package org.example.laboratorymanagement.laboratory.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.laboratory.dto.LaboratoryRequest;
import org.example.laboratorymanagement.laboratory.dto.LaboratoryResponse;
import org.example.laboratorymanagement.laboratory.service.LaboratoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/laboratory")
@Tag(
        name = "Laboratorios",
        description = "Gestión de laboratorios clínicos"
)
public class LaboratoryController {

    private final LaboratoryService laboratoryService;

    public LaboratoryController(LaboratoryService laboratoryService) {
        this.laboratoryService = laboratoryService;
    }

    @Operation(
            summary = "Listar laboratorios",
            description = "Obtiene la lista completa de laboratorios registrados",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de laboratorios",
                            content = @Content(schema = @Schema(implementation = LaboratoryResponse.class))
                    )
            }
    )
    @GetMapping
    public ResponseEntity<List<LaboratoryResponse>> getAllLaboratory() {
        log.info("[GET] Listar laboratorios");
        return ResponseEntity.ok(laboratoryService.findAll());
    }

    @Operation(
            summary = "Crear laboratorio",
            description = "Registra un nuevo laboratorio en el sistema",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Laboratorio creado correctamente",
                            content = @Content(schema = @Schema(implementation = LaboratoryResponse.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Datos inválidos")
            }
    )
    @PostMapping
    public ResponseEntity<LaboratoryResponse> createLaboratory(
            @Valid @RequestBody LaboratoryRequest lab
    ) {
        log.info("[POST] Crear laboratorio: {}", lab.getName());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(laboratoryService.createLaboratory(lab));
    }

    @Operation(
            summary = "Actualizar laboratorio",
            description = "Actualiza los datos de un laboratorio existente",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Laboratorio actualizado",
                            content = @Content(schema = @Schema(implementation = LaboratoryResponse.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Laboratorio no encontrado")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<LaboratoryResponse> updateLaboratory(
            @Parameter(description = "ID del laboratorio", example = "3")
            @PathVariable Long id,
            @Valid @RequestBody LaboratoryRequest lab
    ) {
        log.info("[PUT] Actualizar laboratorio: {}", lab.getName());
        return ResponseEntity.ok(laboratoryService.updateLaboratory(id, lab));
    }

    @Operation(
            summary = "Eliminar laboratorio",
            description = "Elimina un laboratorio por su ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Laboratorio eliminado"),
                    @ApiResponse(responseCode = "404", description = "Laboratorio no encontrado")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLaboratory(
            @Parameter(description = "ID del laboratorio", example = "3")
            @PathVariable Long id
    ) {
        log.info("[DELETE] Eliminar laboratorio: {}", id);
        laboratoryService.deleteLaboratory(id);
        return ResponseEntity.ok("Laboratorio eliminado");
    }
}
