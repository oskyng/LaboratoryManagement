package org.example.laboratorymanagement.analysis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AnalysisResultRequest {
    @NotNull
    private Long userId;
    @NotNull
    private Long laboratoryId;

    @NotBlank
    @Size(max = 120)
    private String testName;

    @Size(max = 120)
    private String resultValue;

    @Size(max = 50)
    private String units;

    @Size(max = 30)
    private String status;

    @Size(max = 500)
    private String attachmentUrl;

    @Size(max = 1000)
    private String observations;
}
