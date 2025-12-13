package org.example.laboratorymanagement.laboratory.service;

import org.example.laboratorymanagement.laboratory.dto.LaboratoryRequest;
import org.example.laboratorymanagement.laboratory.dto.LaboratoryResponse;

import java.util.List;

public interface ILaboratoryService {
    List<LaboratoryResponse> findAll();
    List<LaboratoryResponse> findAllByStatus(String status);
    LaboratoryResponse findById(Long id);
    LaboratoryResponse createLaboratory(LaboratoryRequest laboratory);
    LaboratoryResponse updateLaboratory(Long id, LaboratoryRequest laboratory);
    void deleteLaboratory(Long id);
}
