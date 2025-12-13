package org.example.laboratorymanagement.analysis.service;

import org.example.laboratorymanagement.analysis.model.AnalysisResult;

import java.time.LocalDateTime;
import java.util.List;

public interface IAnalysisResultService {
    AnalysisResult create(AnalysisResult result, Long userId, Long labId);
    AnalysisResult update(Long id, AnalysisResult result);
    void delete(Long id);
    AnalysisResult findById(Long id);
    List<AnalysisResult> listAll();
    List<AnalysisResult> listByUser(Long userId);
    List<AnalysisResult> listByLaboratory(Long labId);
    List<AnalysisResult> listByDateRange(LocalDateTime from, LocalDateTime to);
}
