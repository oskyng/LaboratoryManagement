package org.example.laboratorymanagement.laboratory.repository;

import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ILaboratoryRepository extends JpaRepository<Laboratory,Long> {
    List<Laboratory> findAllByStatus(String status);
}
