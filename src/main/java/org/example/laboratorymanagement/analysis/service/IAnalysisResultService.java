package org.example.laboratorymanagement.analysis.service;

import org.example.laboratorymanagement.analysis.dto.AnalysisResultRequest;
import org.example.laboratorymanagement.analysis.dto.AnalysisResultResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface IAnalysisResultService {
    AnalysisResultResponse create(AnalysisResultRequest request);
    AnalysisResultResponse update(Long id, AnalysisResultRequest request);
    void delete(Long id);
    AnalysisResultResponse findById(Long id);
    List<AnalysisResultResponse> listAll();
    List<AnalysisResultResponse> listByUser(Long userId);
    List<AnalysisResultResponse> listByLaboratory(Long labId);
    List<AnalysisResultResponse> listByDateRange(LocalDateTime from, LocalDateTime to);
}
