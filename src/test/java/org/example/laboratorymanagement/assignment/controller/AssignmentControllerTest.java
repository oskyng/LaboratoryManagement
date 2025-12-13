package org.example.laboratorymanagement.assignment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.laboratorymanagement.assignment.dto.AssignmentRequest;
import org.example.laboratorymanagement.assignment.dto.AssignmentResponse;
import org.example.laboratorymanagement.assignment.service.IAssignmentService;
import org.example.laboratorymanagement.exception.GlobalExceptionHandler;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AssignmentController.class)
@Import(GlobalExceptionHandler.class)
class AssignmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IAssignmentService assignmentService;

    private AssignmentResponse sample() {
        AssignmentResponse a = new AssignmentResponse();
        a.setId(1L);
        a.setUserId(10L);
        a.setLaboratoryId(7L);
        return a;
    }

    @Test
    void assign_created() throws Exception {
        AssignmentRequest req = new AssignmentRequest();
        req.setUserId(10L);
        req.setLaboratoryId(7L);

        BDDMockito.given(assignmentService.assign(10L, 7L)).willReturn(sample());

        mockMvc.perform(post("/api/assignment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void assign_validationError_returnsBadRequest() throws Exception {
        AssignmentRequest req = new AssignmentRequest();
        // Falta userId y laboratoryId -> 400
        mockMvc.perform(post("/api/assignment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void assign_duplicate_returnsServerError() throws Exception {
        AssignmentRequest req = new AssignmentRequest();
        req.setUserId(10L);
        req.setLaboratoryId(7L);

        BDDMockito.given(assignmentService.assign(10L, 7L)).willThrow(new IllegalArgumentException("La asignación ya existe"));

        mockMvc.perform(post("/api/assignment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void assign_userNotFound_returns404() throws Exception {
        AssignmentRequest req = new AssignmentRequest();
        req.setUserId(10L);
        req.setLaboratoryId(7L);

        BDDMockito.given(assignmentService.assign(10L, 7L)).willThrow(new ResourceNotFoundException("Usuario no encontrado"));

        mockMvc.perform(post("/api/assignment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    void listByUser_ok() throws Exception {
        BDDMockito.given(assignmentService.listByUser(10L)).willReturn(List.of(sample()));
        mockMvc.perform(get("/api/assignment/user/10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void listByLab_ok() throws Exception {
        BDDMockito.given(assignmentService.listByLaboratory(7L)).willReturn(List.of(sample()));
        mockMvc.perform(get("/api/assignment/lab/7"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void delete_noContent() throws Exception {
        mockMvc.perform(delete("/api/assignment/1"))
                .andExpect(status().isNoContent());
        BDDMockito.then(assignmentService).should().delete(anyLong());
    }
}
