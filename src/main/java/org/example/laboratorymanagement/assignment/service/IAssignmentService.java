package org.example.laboratorymanagement.assignment.service;

import org.example.laboratorymanagement.assignment.dto.AssignmentResponse;

import java.util.List;

public interface IAssignmentService {
    AssignmentResponse assign(Long userId, Long labId);
    List<AssignmentResponse> listByUser(Long userId);
    List<AssignmentResponse> listByLaboratory(Long labId);
    void delete(Long assignmentId);
}
