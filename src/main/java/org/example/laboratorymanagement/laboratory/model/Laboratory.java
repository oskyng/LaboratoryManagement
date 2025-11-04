package org.example.laboratorymanagement.laboratory.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Data
@Table(name = "LABORATORIES")
public class Laboratory {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_lab")
    @SequenceGenerator(name = "seq_lab", sequenceName = "SEQ_LAB", allocationSize = 1)
    private Long id;

    @NotBlank(message = "El nombre del laboratorio es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Column(nullable = false)
    private String name;

    @Size(max = 200, message = "La dirección no debe exceder los 200 caracteres")
    private String address;

    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "El teléfono debe tener entre 7 y 15 dígitos")
    private String phone;

    @Pattern(regexp = "^(ACTIVO|INACTIVO)$", message = "El estado debe ser ACTIVO o INACTIVO")
    @Column(columnDefinition = "VARCHAR2(10) DEFAULT 'ACTIVO'")
    private String status = "ACTIVO";
}
