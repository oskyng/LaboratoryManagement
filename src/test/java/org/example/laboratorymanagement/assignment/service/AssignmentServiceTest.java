package org.example.laboratorymanagement.assignment.service;

import org.example.laboratorymanagement.assignment.dto.AssignmentResponse;
import org.example.laboratorymanagement.assignment.model.UserLaboratoryAssignment;
import org.example.laboratorymanagement.assignment.repository.IUserLaboratoryAssignmentRepository;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.laboratory.repository.ILaboratoryRepository;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock
    IUserLaboratoryAssignmentRepository assignmentRepository;
    @Mock
    IUserRepository userRepository;
    @Mock
    ILaboratoryRepository laboratoryRepository;

    @InjectMocks
    AssignmentService service;

    @Test
    void assign_ok_createsAssignment() {
        when(assignmentRepository.existsByUser_IdAndLaboratory_Id(1L, 2L)).thenReturn(false);
        User user = new User(); user.setId(1L);
        Laboratory lab = new Laboratory(); lab.setId(2L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(laboratoryRepository.findById(2L)).thenReturn(Optional.of(lab));
        when(assignmentRepository.save(any(UserLaboratoryAssignment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        AssignmentResponse created = service.assign(1L, 2L);
        assertEquals(1L, created.getUserId());
        assertEquals(2L, created.getLaboratoryId());
    }

    @Test
    void assign_duplicate_throwsIllegalArgument() {
        when(assignmentRepository.existsByUser_IdAndLaboratory_Id(1L, 2L)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.assign(1L, 2L));
        verify(userRepository, never()).findById(anyLong());
    }

    @Test
    void assign_userNotFound_throws() {
        when(assignmentRepository.existsByUser_IdAndLaboratory_Id(1L, 2L)).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.assign(1L, 2L));
    }

    @Test
    void assign_labNotFound_throws() {
        when(assignmentRepository.existsByUser_IdAndLaboratory_Id(1L, 2L)).thenReturn(false);
        User user = new User(); user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(laboratoryRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.assign(1L, 2L));
    }

    @Test
    void listAndDelete_delegateToRepository() {
        when(assignmentRepository.findByUser_Id(1L)).thenReturn(List.of(new UserLaboratoryAssignment()));
        when(assignmentRepository.findByLaboratory_Id(2L)).thenReturn(List.of(new UserLaboratoryAssignment()));
        assertEquals(1, service.listByUser(1L).size());
        assertEquals(1, service.listByLaboratory(2L).size());
        service.delete(9L);
        verify(assignmentRepository).deleteById(9L);
    }
}
