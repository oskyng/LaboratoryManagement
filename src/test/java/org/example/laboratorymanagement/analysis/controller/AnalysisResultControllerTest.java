package org.example.laboratorymanagement.analysis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.laboratorymanagement.analysis.dto.AnalysisResultRequest;
import org.example.laboratorymanagement.analysis.model.AnalysisResult;
import org.example.laboratorymanagement.analysis.service.AnalysisResultService;
import org.example.laboratorymanagement.exception.GlobalExceptionHandler;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.user.model.User;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AnalysisResultController.class)
@Import(GlobalExceptionHandler.class)
class AnalysisResultControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AnalysisResultService service;

    private AnalysisResult sample() {
        AnalysisResult ar = new AnalysisResult();
        ar.setId(1L);
        ar.setTestName("Glucosa");
        ar.setStatus("FINAL");
        return ar;
    }

    @Test
    void create_created() throws Exception {
        AnalysisResultRequest req = new AnalysisResultRequest();
        req.setUserId(10L);
        req.setLaboratoryId(7L);
        req.setTestName("Glucosa");

        BDDMockito.given(service.create(any(AnalysisResult.class), eq(10L), eq(7L))).willReturn(sample());

        mockMvc.perform(post("/api/analysis-results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void listAll_ok() throws Exception {
        BDDMockito.given(service.listAll()).willReturn(List.of(sample()));
        mockMvc.perform(get("/api/analysis-results"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void findById_ok() throws Exception {
        BDDMockito.given(service.findById(1L)).willReturn(sample());
        mockMvc.perform(get("/api/analysis-results/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void listByUser_ok() throws Exception {
        BDDMockito.given(service.listByUser(10L)).willReturn(List.of(sample()));
        mockMvc.perform(get("/api/analysis-results/by-user/10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void listByLab_ok() throws Exception {
        BDDMockito.given(service.listByLaboratory(7L)).willReturn(List.of(sample()));
        mockMvc.perform(get("/api/analysis-results/by-lab/7"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void listByDate_ok() throws Exception {
        BDDMockito.given(service.listByDateRange(any(LocalDateTime.class), any(LocalDateTime.class)))
                .willReturn(List.of(sample()));
        String from = "2025-01-01T00:00:00";
        String to = "2025-12-31T23:59:59";
        mockMvc.perform(get("/api/analysis-results/by-date")
                        .param("from", from)
                        .param("to", to))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void update_ok() throws Exception {
        BDDMockito.given(service.update(eq(1L), any(AnalysisResult.class))).willReturn(sample());
        String json = "{" +
                "\"user\":{\"id\":10}," +
                "\"laboratory\":{\"id\":7}," +
                "\"testName\":\"Glucosa\"" +
                "}";
        mockMvc.perform(put("/api/analysis-results/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void delete_noContent() throws Exception {
        mockMvc.perform(delete("/api/analysis-results/1"))
                .andExpect(status().isNoContent());
    }
}
