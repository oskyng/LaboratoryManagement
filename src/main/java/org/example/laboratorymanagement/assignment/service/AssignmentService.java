package org.example.laboratorymanagement.assignment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.assignment.dto.AssignmentResponse;
import org.example.laboratorymanagement.assignment.model.UserLaboratoryAssignment;
import org.example.laboratorymanagement.assignment.repository.IUserLaboratoryAssignmentRepository;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.laboratory.repository.ILaboratoryRepository;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.repository.IUserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssignmentService implements IAssignmentService {

    private final IUserLaboratoryAssignmentRepository assignmentRepository;
    private final IUserRepository userRepository;
    private final ILaboratoryRepository laboratoryRepository;

    @Override
    public AssignmentResponse assign(Long userId, Long labId) {
        log.info("Asignando laboratorio {} al usuario {}", labId, userId);

        if (assignmentRepository.existsByUser_IdAndLaboratory_Id(userId, labId)) {
            throw new IllegalArgumentException("La asignación ya existe");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        Laboratory lab = laboratoryRepository.findById(labId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + labId));

        UserLaboratoryAssignment assignment = new UserLaboratoryAssignment();
        assignment.setUser(user);
        assignment.setLaboratory(lab);
        UserLaboratoryAssignment saved = assignmentRepository.save(assignment);
        return toResponse(saved);
    }

    @Override
    public List<AssignmentResponse> listByUser(Long userId) {
        return assignmentRepository.findByUser_Id(userId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<AssignmentResponse> listByLaboratory(Long labId) {
        return assignmentRepository.findByLaboratory_Id(labId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public void delete(Long assignmentId) {
        assignmentRepository.deleteById(assignmentId);
    }

    private AssignmentResponse toResponse(UserLaboratoryAssignment assignment) {
        AssignmentResponse dto = new AssignmentResponse();
        dto.setId(assignment.getId());
        dto.setUserId(assignment.getUser() != null ? assignment.getUser().getId() : null);
        dto.setLaboratoryId(assignment.getLaboratory() != null ? assignment.getLaboratory().getId() : null);
        dto.setAssignedAt(assignment.getAssignedAt());
        return dto;
    }
}
