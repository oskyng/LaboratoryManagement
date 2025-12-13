package org.example.laboratorymanagement.user.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private Long id;
    private String fullName;
    private String email;
    private String role; // nombre del rol
}
