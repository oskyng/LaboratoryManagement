package org.example.laboratorymanagement.analysis.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnalysisResultResponse {
    private Long id;
    private Long userId;
    private Long laboratoryId;
    private String testName;
    private String resultValue;
    private String units;
    private String status;
    private LocalDateTime createdAt;
    private String attachmentUrl;
    private String observations;
}
