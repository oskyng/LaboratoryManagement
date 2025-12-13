package org.example.laboratorymanagement.laboratory.service;

import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.laboratory.dto.LaboratoryRequest;
import org.example.laboratorymanagement.laboratory.dto.LaboratoryResponse;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.laboratory.repository.ILaboratoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LaboratoryService implements ILaboratoryService {
    private final ILaboratoryRepository laboratoryRepository;

    public LaboratoryService(ILaboratoryRepository laboratoryRepository) {
        this.laboratoryRepository = laboratoryRepository;
    }

    @Override
    public List<LaboratoryResponse> findAll() {
        return laboratoryRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<LaboratoryResponse> findAllByStatus(String status) {
        log.info("Buscando laboratorios por estatus: {}", status);
        return laboratoryRepository.findAllByStatus(status).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public LaboratoryResponse findById(Long id) {
        log.info("Buscando laboratorios por id: {}", id);
        Laboratory lab = laboratoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + id));
        return toResponse(lab);
    }

    @Override
    public LaboratoryResponse createLaboratory(LaboratoryRequest request) {
        log.info("Creando laboratorio: {}", request.getName());
        // No se valida ID porque viene desde request (sin id)
        Laboratory lab = new Laboratory();
        lab.setName(request.getName());
        lab.setAddress(request.getAddress());
        lab.setPhone(request.getPhone());
        if (request.getStatus() != null) {
            lab.setStatus(request.getStatus());
        }

        Laboratory saved = laboratoryRepository.save(lab);
        return toResponse(saved);
    }

    @Override
    public LaboratoryResponse updateLaboratory(Long id, LaboratoryRequest request) {
        log.info("Actualizando laboratorio: {}", id);
        Laboratory foundLab = laboratoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + id));

        if (request.getName() != null) foundLab.setName(request.getName());
        if (request.getAddress() != null) foundLab.setAddress(request.getAddress());
        if (request.getPhone() != null) foundLab.setPhone(request.getPhone());
        if (request.getStatus() != null) foundLab.setStatus(request.getStatus());

        Laboratory updated = laboratoryRepository.save(foundLab);
        return toResponse(updated);
    }

    @Override
    public void deleteLaboratory(Long id) {
        log.info("Eliminando laboratorio: {}", id);
        Laboratory foundLab = laboratoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + id));
        laboratoryRepository.delete(foundLab);
    }

    private LaboratoryResponse toResponse(Laboratory lab) {
        LaboratoryResponse dto = new LaboratoryResponse();
        dto.setId(lab.getId());
        dto.setName(lab.getName());
        dto.setAddress(lab.getAddress());
        dto.setPhone(lab.getPhone());
        dto.setStatus(lab.getStatus());
        return dto;
    }
}
