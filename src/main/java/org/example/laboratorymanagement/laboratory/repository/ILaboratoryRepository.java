package org.example.laboratorymanagement.laboratory.repository;

import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ILaboratoryRepository extends JpaRepository<Laboratory,Long> {
    List<Laboratory> findAllByStatus(String status);
}
