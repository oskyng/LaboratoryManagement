package org.example.laboratorymanagement.assignment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.assignment.dto.AssignmentRequest;
import org.example.laboratorymanagement.assignment.dto.AssignmentResponse;
import org.example.laboratorymanagement.assignment.service.IAssignmentService;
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
@RequestMapping("/api/assignment")
@RequiredArgsConstructor
@Tag(
        name = "Asignaciones",
        description = "Asignación de usuarios a laboratorios"
)
public class AssignmentController {

    private final IAssignmentService assignmentService;

    @Operation(
            summary = "Asignar laboratorio a usuario",
            description = "Crea una asignación entre un usuario y un laboratorio",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Asignación creada correctamente",
                            content = @Content(schema = @Schema(implementation = AssignmentResponse.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
                    @ApiResponse(responseCode = "404", description = "Usuario o laboratorio no encontrado")
            }
    )
    @PostMapping
    public ResponseEntity<AssignmentResponse> assign(
            @Valid @RequestBody AssignmentRequest request
    ) {
        log.info(
                "[POST] Asignar laboratorio {} a usuario {}",
                request.getLaboratoryId(),
                request.getUserId()
        );

        AssignmentResponse created =
                assignmentService.assign(request.getUserId(), request.getLaboratoryId());

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Listar asignaciones por usuario",
            description = "Obtiene todos los laboratorios asignados a un usuario",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de asignaciones por usuario",
                            content = @Content(schema = @Schema(implementation = AssignmentResponse.class))
                    )
            }
    )
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AssignmentResponse>> listByUser(
            @Parameter(description = "ID del usuario", example = "5")
            @PathVariable Long userId
    ) {
        log.info("[GET] Listar asignaciones por usuario {}", userId);
        return ResponseEntity.ok(assignmentService.listByUser(userId));
    }

    @Operation(
            summary = "Listar asignaciones por laboratorio",
            description = "Obtiene todos los usuarios asignados a un laboratorio",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de asignaciones por laboratorio",
                            content = @Content(schema = @Schema(implementation = AssignmentResponse.class))
                    )
            }
    )
    @GetMapping("/lab/{labId}")
    public ResponseEntity<List<AssignmentResponse>> listByLab(
            @Parameter(description = "ID del laboratorio", example = "3")
            @PathVariable Long labId
    ) {
        log.info("[GET] Listar asignaciones por laboratorio {}", labId);
        return ResponseEntity.ok(assignmentService.listByLaboratory(labId));
    }

    @Operation(
            summary = "Eliminar asignación",
            description = "Elimina una asignación de usuario a laboratorio",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Asignación eliminada"),
                    @ApiResponse(responseCode = "404", description = "Asignación no encontrada")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la asignación", example = "10")
            @PathVariable Long id
    ) {
        log.info("[DELETE] Eliminar asignación {}", id);
        assignmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
