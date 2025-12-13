package org.example.laboratorymanagement.analysis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisResultService implements IAnalysisResultService {

    private final IAnalysisResultRepository repository;
    private final IUserRepository userRepository;
    private final ILaboratoryRepository laboratoryRepository;

    @Override
    public AnalysisResult create(AnalysisResult result, Long userId, Long labId) {
        log.info("Creando resultado de análisis '{}' para user {} en lab {}", result.getTestName(), userId, labId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        Laboratory lab = laboratoryRepository.findById(labId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + labId));
        result.setUser(user);
        result.setLaboratory(lab);
        if (result.getStatus() == null || result.getStatus().isBlank()) {
            result.setStatus("FINAL");
        }
        return repository.save(result);
    }

    @Override
    public AnalysisResult update(Long id, AnalysisResult payload) {
        AnalysisResult found = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resultado no encontrado con ID: " + id));
        found.setTestName(payload.getTestName());
        found.setResultValue(payload.getResultValue());
        found.setUnits(payload.getUnits());
        if (payload.getStatus() != null) found.setStatus(payload.getStatus());
        found.setAttachmentUrl(payload.getAttachmentUrl());
        found.setObservations(payload.getObservations());
        return repository.save(found);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public AnalysisResult findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resultado no encontrado con ID: " + id));
    }

    @Override
    public List<AnalysisResult> listAll() {
        return repository.findAll();
    }

    @Override
    public List<AnalysisResult> listByUser(Long userId) {
        return repository.findByUser_Id(userId);
    }

    @Override
    public List<AnalysisResult> listByLaboratory(Long labId) {
        return repository.findByLaboratory_Id(labId);
    }

    @Override
    public List<AnalysisResult> listByDateRange(LocalDateTime from, LocalDateTime to) {
        return repository.findByCreatedAtBetween(from, to);
    }
}
