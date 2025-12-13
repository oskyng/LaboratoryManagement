package org.example.laboratorymanagement.assignment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignmentRequest {
    @NotNull
    private Long userId;
    @NotNull
    private Long laboratoryId;
}
