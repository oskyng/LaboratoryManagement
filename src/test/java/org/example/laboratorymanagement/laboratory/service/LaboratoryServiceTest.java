package org.example.laboratorymanagement.laboratory.service;

import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.laboratory.dto.LaboratoryRequest;
import org.example.laboratorymanagement.laboratory.dto.LaboratoryResponse;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.laboratory.repository.ILaboratoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LaboratoryServiceTest {

    @Mock
    ILaboratoryRepository repository;

    @InjectMocks
    LaboratoryService service;

    private Laboratory lab;

    @BeforeEach
    void setup() {
        lab = new Laboratory();
        lab.setId(1L);
        lab.setName("Lab A");
        lab.setAddress("Av 123");
        lab.setPhone("+1234567");
        lab.setStatus("ACTIVO");
    }

    @Test
    void findAll_returnsList() {
        when(repository.findAll()).thenReturn(Arrays.asList(lab));
        List<LaboratoryResponse> list = service.findAll();
        assertEquals(1, list.size());
        verify(repository).findAll();
    }

    @Test
    void findAllByStatus_returnsFilteredList() {
        when(repository.findAllByStatus("ACTIVO")).thenReturn(List.of(lab));
        List<LaboratoryResponse> list = service.findAllByStatus("ACTIVO");
        assertEquals(1, list.size());
        assertEquals("ACTIVO", list.get(0).getStatus());
    }

    @Test
    void findById_found() {
        when(repository.findById(1L)).thenReturn(Optional.of(lab));
        LaboratoryResponse found = service.findById(1L);
        assertEquals("Lab A", found.getName());
    }

    @Test
    void findById_notFound_throws() {
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(2L));
    }

    @Test
    void createLaboratory_ok_whenNotExists() {
        when(repository.save(any(Laboratory.class))).thenAnswer(i -> {
            Laboratory l = i.getArgument(0);
            l.setId(1L);
            return l;
        });
        LaboratoryRequest req = new LaboratoryRequest();
        req.setName("Lab A");
        req.setAddress("Av 123");
        req.setPhone("+1234567");
        req.setStatus("ACTIVO");
        LaboratoryResponse created = service.createLaboratory(req);
        assertEquals("Lab A", created.getName());
        verify(repository).save(any(Laboratory.class));
    }

    @Test
    void updateLaboratory_ok() {
        when(repository.findById(1L)).thenReturn(Optional.of(lab));
        when(repository.save(any(Laboratory.class))).thenAnswer(i -> i.getArgument(0));

        LaboratoryRequest update = new LaboratoryRequest();
        update.setName("Nuevo");
        update.setAddress("Dir");
        update.setPhone("+7654321");
        update.setStatus("INACTIVO");

        LaboratoryResponse updated = service.updateLaboratory(1L, update);
        assertEquals("Nuevo", updated.getName());
        assertEquals("INACTIVO", updated.getStatus());
    }

    @Test
    void updateLaboratory_notFound_throws() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.updateLaboratory(1L, new LaboratoryRequest()));
    }

    @Test
    void deleteLaboratory_ok() {
        when(repository.findById(1L)).thenReturn(Optional.of(lab));
        service.deleteLaboratory(1L);
        verify(repository).delete(lab);
    }

    @Test
    void deleteLaboratory_notFound_throws() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.deleteLaboratory(1L));
        verify(repository, never()).delete(any());
    }
}
