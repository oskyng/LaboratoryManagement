package org.example.laboratorymanagement.assignment.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.user.model.User;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "USER_LAB_ASSIGNMENTS")
public class UserLaboratoryAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_user_lab")
    @SequenceGenerator(name = "seq_user_lab", sequenceName = "SEQ_USER_LAB", allocationSize = 1)
    private Long id;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "laboratory_id", nullable = false)
    private Laboratory laboratory;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt = LocalDateTime.now();
}
