package org.example.laboratorymanagement.analysis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.analysis.dto.AnalysisResultRequest;
import org.example.laboratorymanagement.analysis.dto.AnalysisResultResponse;
import org.example.laboratorymanagement.analysis.model.AnalysisResult;
import org.example.laboratorymanagement.analysis.repository.IAnalysisResultRepository;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.laboratory.repository.ILaboratoryRepository;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.repository.IUserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisResultService implements IAnalysisResultService {

    private final IAnalysisResultRepository repository;
    private final IUserRepository userRepository;
    private final ILaboratoryRepository laboratoryRepository;

    @Override
    public AnalysisResultResponse create(AnalysisResultRequest request) {
        log.info("Creando resultado de análisis '{}' para user {} en lab {}", request.getTestName(), request.getUserId(), request.getLaboratoryId());
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + request.getUserId()));
        Laboratory lab = laboratoryRepository.findById(request.getLaboratoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + request.getLaboratoryId()));

        AnalysisResult result = new AnalysisResult();
        result.setUser(user);
        result.setLaboratory(lab);
        result.setTestName(request.getTestName());
        result.setResultValue(request.getResultValue());
        result.setUnits(request.getUnits());
        result.setStatus(request.getStatus() == null || request.getStatus().isBlank() ? "FINAL" : request.getStatus());
        result.setAttachmentUrl(request.getAttachmentUrl());
        result.setObservations(request.getObservations());

        AnalysisResult saved = repository.save(result);
        return toResponse(saved);
    }

    @Override
    public AnalysisResultResponse update(Long id, AnalysisResultRequest request) {
        AnalysisResult found = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resultado no encontrado con ID: " + id));
        if (request.getTestName() != null) found.setTestName(request.getTestName());
        if (request.getResultValue() != null) found.setResultValue(request.getResultValue());
        if (request.getUnits() != null) found.setUnits(request.getUnits());
        if (request.getStatus() != null) found.setStatus(request.getStatus());
        if (request.getAttachmentUrl() != null) found.setAttachmentUrl(request.getAttachmentUrl());
        if (request.getObservations() != null) found.setObservations(request.getObservations());
        AnalysisResult updated = repository.save(found);
        return toResponse(updated);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public AnalysisResultResponse findById(Long id) {
        AnalysisResult res = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resultado no encontrado con ID: " + id));
        return toResponse(res);
    }

    @Override
    public List<AnalysisResultResponse> listAll() {
        return repository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<AnalysisResultResponse> listByUser(Long userId) {
        return repository.findByUser_Id(userId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<AnalysisResultResponse> listByLaboratory(Long labId) {
        return repository.findByLaboratory_Id(labId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<AnalysisResultResponse> listByDateRange(LocalDateTime from, LocalDateTime to) {
        return repository.findByCreatedAtBetween(from, to).stream().map(this::toResponse).collect(Collectors.toList());
    }

    private AnalysisResultResponse toResponse(AnalysisResult result) {
        AnalysisResultResponse dto = new AnalysisResultResponse();
        dto.setId(result.getId());
        dto.setUserId(result.getUser() != null ? result.getUser().getId() : null);
        dto.setLaboratoryId(result.getLaboratory() != null ? result.getLaboratory().getId() : null);
        dto.setTestName(result.getTestName());
        dto.setResultValue(result.getResultValue());
        dto.setUnits(result.getUnits());
        dto.setStatus(result.getStatus());
        dto.setCreatedAt(result.getCreatedAt());
        dto.setAttachmentUrl(result.getAttachmentUrl());
        dto.setObservations(result.getObservations());
        return dto;
    }
}
