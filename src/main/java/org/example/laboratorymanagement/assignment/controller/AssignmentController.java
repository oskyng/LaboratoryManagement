package org.example.laboratorymanagement.assignment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.assignment.dto.AssignmentRequest;
import org.example.laboratorymanagement.assignment.model.UserLaboratoryAssignment;
import org.example.laboratorymanagement.assignment.service.IAssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/assignment")
@RequiredArgsConstructor
public class AssignmentController {

    private final IAssignmentService assignmentService;

    @PostMapping
    public ResponseEntity<UserLaboratoryAssignment> assign(@Valid @RequestBody AssignmentRequest request) {
        log.info("[POST] Asignar laboratorio {} a usuario {}", request.getLaboratoryId(), request.getUserId());
        UserLaboratoryAssignment created = assignmentService.assign(request.getUserId(), request.getLaboratoryId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> listByUser(@PathVariable Long userId) {
        log.info("[GET] Listar asignaciones por usuario {}", userId);
        return ResponseEntity.ok(assignmentService.listByUser(userId));
    }

    @GetMapping("/lab/{labId}")
    public ResponseEntity<?> listByLab(@PathVariable Long labId) {
        log.info("[GET] Listar asignaciones por laboratorio {}", labId);
        return ResponseEntity.ok(assignmentService.listByLaboratory(labId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("[DELETE] Eliminar asignación {}", id);
        assignmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
