package org.example.laboratorymanagement.analysis.repository;

import org.example.laboratorymanagement.analysis.model.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface IAnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {
    List<AnalysisResult> findByUser_Id(Long userId);
    List<AnalysisResult> findByLaboratory_Id(Long labId);
    List<AnalysisResult> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);
}
