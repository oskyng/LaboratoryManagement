package org.example.laboratorymanagement.assignment.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssignmentResponse {
    private Long id;
    private Long userId;
    private Long laboratoryId;
    private LocalDateTime assignedAt;
}
