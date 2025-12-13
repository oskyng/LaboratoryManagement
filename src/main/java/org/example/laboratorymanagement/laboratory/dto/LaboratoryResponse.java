package org.example.laboratorymanagement.laboratory.dto;

import lombok.Data;

@Data
public class LaboratoryResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String status;
}
