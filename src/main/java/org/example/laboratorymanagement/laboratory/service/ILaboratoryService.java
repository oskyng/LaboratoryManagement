package org.example.laboratorymanagement.laboratory.service;

import org.example.laboratorymanagement.laboratory.model.Laboratory;

import java.util.List;

public interface ILaboratoryService {
    List<Laboratory> findAll();
    List<Laboratory> findAllByStatus(String status);
    Laboratory findById(Long id);
    Laboratory createLaboratory(Laboratory laboratory);
    Laboratory updateLaboratory(Long id,Laboratory laboratory);
    void deleteLaboratory(Long id);
}
