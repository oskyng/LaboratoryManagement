package org.example.laboratorymanagement.laboratory.service;

import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.laboratory.repository.ILaboratoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class LaboratoryService implements ILaboratoryService {
    private final ILaboratoryRepository laboratoryRepository;

    public LaboratoryService(ILaboratoryRepository laboratoryRepository) {
        this.laboratoryRepository = laboratoryRepository;
    }

    @Override
    public List<Laboratory> findAll() {
        return laboratoryRepository.findAll();
    }

    @Override
    public List<Laboratory> findAllByStatus(String status) {
        log.info("Buscando laboratorios por estatus: {}", status);
        return laboratoryRepository.findAllByStatus(status);
    }

    @Override
    public Laboratory findById(Long id) {
        log.info("Buscando laboratorios por id: {}", id);
        return laboratoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + id));
    }

    @Override
    public Laboratory createLaboratory(Laboratory laboratory) {
        log.info("Creando laboratorio: {}", laboratory.getName());
        Optional<Laboratory> foundLab =  laboratoryRepository.findById(laboratory.getId());

        if (foundLab.isPresent()) {
            log.warn("Intento de guardar un laboratorio que existe: {} - {}", laboratory.getId(), laboratory.getName());
            throw new IllegalArgumentException("Ya existe el laboratorio.");
        }

        return laboratoryRepository.save(laboratory);
    }

    @Override
    public Laboratory updateLaboratory(Long id, Laboratory laboratory) {
        log.info("Actualizando laboratorio: {}", id);
        Laboratory foundLab = laboratoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + id));

        foundLab.setName(laboratory.getName());
        foundLab.setAddress(laboratory.getAddress());
        foundLab.setPhone(laboratory.getPhone());
        foundLab.setStatus(laboratory.getStatus());

        return laboratoryRepository.save(foundLab);
    }

    @Override
    public void deleteLaboratory(Long id) {
        log.info("Eliminando laboratorio: {}", id);
        Laboratory foundLab = laboratoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + id));
        laboratoryRepository.delete(foundLab);
    }
}
