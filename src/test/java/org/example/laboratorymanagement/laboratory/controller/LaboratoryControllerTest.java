package org.example.laboratorymanagement.laboratory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.laboratorymanagement.exception.GlobalExceptionHandler;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.laboratory.service.LaboratoryService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = LaboratoryController.class)
@Import(GlobalExceptionHandler.class)
class LaboratoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LaboratoryService laboratoryService;

    private Laboratory buildValidLab() {
        Laboratory lab = new Laboratory();
        lab.setId(1L);
        lab.setName("Lab X");
        lab.setAddress("Av 1");
        lab.setPhone("+1234567");
        lab.setStatus("ACTIVO");
        return lab;
    }

    @Test
    void getAllLaboratory_returnsOk() throws Exception {
        given(laboratoryService.findAll()).willReturn(List.of(buildValidLab()));

        mockMvc.perform(get("/api/laboratory"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void createLaboratory_created() throws Exception {
        Laboratory lab = buildValidLab();
        given(laboratoryService.createLaboratory(any(Laboratory.class))).willReturn(lab);

        mockMvc.perform(post("/api/laboratory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lab)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void createLaboratory_validationError_returnsBadRequest() throws Exception {
        Laboratory invalid = new Laboratory();
        invalid.setName("A"); // too short
        invalid.setPhone("abc"); // invalid pattern

        mockMvc.perform(post("/api/laboratory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("errores")));
    }

    @Test
    void updateLaboratory_ok() throws Exception {
        Laboratory payload = buildValidLab();
        given(laboratoryService.updateLaboratory(eq(1L), any(Laboratory.class))).willReturn(payload);

        mockMvc.perform(put("/api/laboratory/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void updateLaboratory_notFound_mapsTo404() throws Exception {
        Laboratory payload = buildValidLab();
        Mockito.doThrow(new ResourceNotFoundException("no existe"))
                .when(laboratoryService).updateLaboratory(eq(99L), any(Laboratory.class));

        mockMvc.perform(put("/api/laboratory/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteLaboratory_ok() throws Exception {
        mockMvc.perform(delete("/api/laboratory/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("eliminado")));
    }
}
