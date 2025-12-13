package org.example.laboratorymanagement.assignment.repository;

import org.example.laboratorymanagement.assignment.model.UserLaboratoryAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IUserLaboratoryAssignmentRepository extends JpaRepository<UserLaboratoryAssignment, Long> {
    List<UserLaboratoryAssignment> findByUser_Id(Long userId);
    List<UserLaboratoryAssignment> findByLaboratory_Id(Long laboratoryId);
    boolean existsByUser_IdAndLaboratory_Id(Long userId, Long laboratoryId);
}
