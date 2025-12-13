package org.example.laboratorymanagement.analysis.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.analysis.dto.AnalysisResultRequest;
import org.example.laboratorymanagement.analysis.dto.AnalysisResultResponse;
import org.example.laboratorymanagement.analysis.service.AnalysisResultService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Slf4j
@RestController
@RequestMapping("/api/analysis-results")
@Tag(
        name = "Resultados de Análisis",
        description = "Gestión de resultados de análisis clínicos por usuario y laboratorio"
)
public class AnalysisResultController {

    private final AnalysisResultService service;

    public AnalysisResultController(AnalysisResultService service) {
        this.service = service;
    }

    @Operation(
            summary = "Crear resultado de análisis",
            description = "Registra un nuevo resultado de análisis asociado a un usuario y laboratorio",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Resultado creado correctamente",
                            content = @Content(schema = @Schema(implementation = AnalysisResultResponse.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
                    @ApiResponse(responseCode = "404", description = "Usuario o laboratorio no encontrado")
            }
    )
    @PostMapping
    public ResponseEntity<AnalysisResultResponse> create(
            @Valid @RequestBody AnalysisResultRequest request
    ) {
        log.info(
                "[POST] Crear resultado de análisis '{}' para user {} en lab {}",
                request.getTestName(),
                request.getUserId(),
                request.getLaboratoryId()
        );

        AnalysisResultResponse created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Listar resultados de análisis",
            description = "Obtiene todos los resultados de análisis registrados",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de resultados",
                            content = @Content(schema = @Schema(implementation = AnalysisResultResponse.class))
                    )
            }
    )
    @GetMapping
    public ResponseEntity<List<AnalysisResultResponse>> listAll() {
        log.info("[GET] Listar resultados de análisis");
        return ResponseEntity.ok(service.listAll());
    }

    @Operation(
            summary = "Obtener resultado por ID",
            description = "Busca un resultado de análisis por su identificador",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Resultado encontrado",
                            content = @Content(schema = @Schema(implementation = AnalysisResultResponse.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Resultado no encontrado")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<AnalysisResultResponse> findById(
            @Parameter(description = "ID del resultado de análisis", example = "10")
            @PathVariable Long id
    ) {
        log.info("[GET] Obtener resultado de análisis ID: {}", id);
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(
            summary = "Listar resultados por usuario",
            description = "Obtiene los resultados de análisis asociados a un usuario",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de resultados por usuario",
                            content = @Content(schema = @Schema(implementation = AnalysisResultResponse.class))
                    )
            }
    )
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<AnalysisResultResponse>> listByUser(
            @Parameter(description = "ID del usuario", example = "5")
            @PathVariable Long userId
    ) {
        log.info("[GET] Listar resultados por usuario {}", userId);
        return ResponseEntity.ok(service.listByUser(userId));
    }

    @Operation(
            summary = "Listar resultados por laboratorio",
            description = "Obtiene los resultados de análisis asociados a un laboratorio",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de resultados por laboratorio",
                            content = @Content(schema = @Schema(implementation = AnalysisResultResponse.class))
                    )
            }
    )
    @GetMapping("/by-lab/{labId}")
    public ResponseEntity<List<AnalysisResultResponse>> listByLaboratory(
            @Parameter(description = "ID del laboratorio", example = "3")
            @PathVariable Long labId
    ) {
        log.info("[GET] Listar resultados por laboratorio {}", labId);
        return ResponseEntity.ok(service.listByLaboratory(labId));
    }

    @Operation(
            summary = "Listar resultados por rango de fechas",
            description = "Obtiene los resultados de análisis entre dos fechas",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de resultados por rango de fechas",
                            content = @Content(schema = @Schema(implementation = AnalysisResultResponse.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Formato de fecha inválido")
            }
    )
    @GetMapping("/by-date")
    public ResponseEntity<List<AnalysisResultResponse>> listByDateRange(
            @Parameter(
                    description = "Fecha inicial (ISO-8601)",
                    example = "2025-01-01T00:00:00"
            )
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @Parameter(
                    description = "Fecha final (ISO-8601)",
                    example = "2025-01-31T23:59:59"
            )
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to
    ) {
        log.info("[GET] Listar resultados entre {} y {}", from, to);
        return ResponseEntity.ok(service.listByDateRange(from, to));
    }

    @Operation(
            summary = "Actualizar resultado de análisis",
            description = "Actualiza los datos de un resultado de análisis existente",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Resultado actualizado",
                            content = @Content(schema = @Schema(implementation = AnalysisResultResponse.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Resultado no encontrado")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<AnalysisResultResponse> update(
            @Parameter(description = "ID del resultado de análisis", example = "10")
            @PathVariable Long id,
            @Valid @RequestBody AnalysisResultRequest request
    ) {
        log.info("[PUT] Actualizar resultado de análisis ID: {}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(
            summary = "Eliminar resultado de análisis",
            description = "Elimina un resultado de análisis por su ID",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Resultado eliminado"),
                    @ApiResponse(responseCode = "404", description = "Resultado no encontrado")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID del resultado de análisis", example = "10")
            @PathVariable Long id
    ) {
        log.info("[DELETE] Eliminar resultado de análisis ID: {}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
