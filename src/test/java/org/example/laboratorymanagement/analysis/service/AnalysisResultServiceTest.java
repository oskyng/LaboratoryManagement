package org.example.laboratorymanagement.analysis.service;

import org.example.laboratorymanagement.analysis.dto.AnalysisResultRequest;
import org.example.laboratorymanagement.analysis.dto.AnalysisResultResponse;
import org.example.laboratorymanagement.analysis.model.AnalysisResult;
import org.example.laboratorymanagement.analysis.repository.IAnalysisResultRepository;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.laboratory.repository.ILaboratoryRepository;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalysisResultServiceTest {

    @Mock
    IAnalysisResultRepository repository;
    @Mock
    IUserRepository userRepository;
    @Mock
    ILaboratoryRepository laboratoryRepository;

    @InjectMocks
    AnalysisResultService service;

    private User user;
    private Laboratory lab;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(10L);
        user.setFullName("John");
        user.setEmail("john@example.com");
        user.setPassword("secret");

        lab = new Laboratory();
        lab.setId(7L);
        lab.setName("Lab Central");
        lab.setStatus("ACTIVO");
    }

    @Test
    void create_ok_setsUserLab_andDefaultStatusWhenBlank() {
        AnalysisResultRequest req = new AnalysisResultRequest();
        req.setUserId(10L);
        req.setLaboratoryId(7L);
        req.setTestName("Glucosa");

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(laboratoryRepository.findById(7L)).thenReturn(Optional.of(lab));
        when(repository.save(any(AnalysisResult.class))).thenAnswer(i -> i.getArgument(0));

        AnalysisResultResponse created = service.create(req);
        assertEquals("Glucosa", created.getTestName());
        assertEquals(10L, created.getUserId());
        assertEquals(7L, created.getLaboratoryId());
        assertEquals("FINAL", created.getStatus());
    }

    @Test
    void create_userNotFound_throws() {
        AnalysisResultRequest req = new AnalysisResultRequest();
        req.setUserId(10L);
        req.setLaboratoryId(7L);
        req.setTestName("Glucosa");
        when(userRepository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.create(req));
        verify(repository, never()).save(any());
    }

    @Test
    void create_labNotFound_throws() {
        AnalysisResultRequest req = new AnalysisResultRequest();
        req.setUserId(10L);
        req.setLaboratoryId(7L);
        req.setTestName("Glucosa");
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(laboratoryRepository.findById(7L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.create(req));
        verify(repository, never()).save(any());
    }

    @Test
    void update_ok_updatesFields_andKeepsStatusWhenNull() {
        AnalysisResult existing = new AnalysisResult();
        existing.setId(1L);
        existing.setTestName("Glucosa");
        existing.setStatus("FINAL");

        AnalysisResultRequest payload = new AnalysisResultRequest();
        payload.setTestName("Hemograma");
        payload.setResultValue("Normal");
        payload.setUnits("mg/dL");
        payload.setStatus(null); // no debe cambiar el status existente
        payload.setAttachmentUrl("http://file");
        payload.setObservations("OK");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(AnalysisResult.class))).thenAnswer(i -> i.getArgument(0));

        AnalysisResultResponse updated = service.update(1L, payload);
        assertEquals("Hemograma", updated.getTestName());
        assertEquals("Normal", updated.getResultValue());
        assertEquals("mg/dL", updated.getUnits());
        assertEquals("FINAL", updated.getStatus());
        assertEquals("http://file", updated.getAttachmentUrl());
        assertEquals("OK", updated.getObservations());
    }

    @Test
    void update_ok_setsStatusWhenProvided() {
        AnalysisResult existing = new AnalysisResult();
        existing.setId(2L);
        existing.setTestName("X");
        existing.setStatus("FINAL");

        AnalysisResultRequest payload = new AnalysisResultRequest();
        payload.setTestName("Y");
        payload.setStatus("DRAFT");

        when(repository.findById(2L)).thenReturn(Optional.of(existing));
        when(repository.save(any(AnalysisResult.class))).thenAnswer(i -> i.getArgument(0));

        AnalysisResultResponse updated = service.update(2L, payload);
        assertEquals("DRAFT", updated.getStatus());
    }

    @Test
    void update_notFound_throws() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.update(9L, new AnalysisResultRequest()));
    }

    @Test
    void findById_ok_and_notFound() {
        AnalysisResult ar = new AnalysisResult();
        ar.setId(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(ar));
        assertEquals(5L, service.findById(5L).getId());

        when(repository.findById(6L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(6L));
    }

    @Test
    void list_methods_delegateToRepository() {
        when(repository.findAll()).thenReturn(List.of(new AnalysisResult()));
        assertEquals(1, service.listAll().size());

        when(repository.findByUser_Id(10L)).thenReturn(List.of(new AnalysisResult()));
        assertEquals(1, service.listByUser(10L).size());

        when(repository.findByLaboratory_Id(7L)).thenReturn(List.of(new AnalysisResult()));
        assertEquals(1, service.listByLaboratory(7L).size());

        LocalDateTime from = LocalDateTime.now().minusDays(1);
        LocalDateTime to = LocalDateTime.now();
        when(repository.findByCreatedAtBetween(from, to)).thenReturn(List.of(new AnalysisResult()));
        assertEquals(1, service.listByDateRange(from, to).size());
    }
}
