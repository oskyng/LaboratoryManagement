package org.example.laboratorymanagement.assignment.service;

import org.example.laboratorymanagement.assignment.model.UserLaboratoryAssignment;

import java.util.List;

public interface IAssignmentService {
    UserLaboratoryAssignment assign(Long userId, Long labId);
    List<UserLaboratoryAssignment> listByUser(Long userId);
    List<UserLaboratoryAssignment> listByLaboratory(Long labId);
    void delete(Long assignmentId);
}
