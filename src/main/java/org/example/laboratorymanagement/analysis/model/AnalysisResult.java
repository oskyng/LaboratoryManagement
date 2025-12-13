package org.example.laboratorymanagement.analysis.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.example.laboratorymanagement.laboratory.model.Laboratory;
import org.example.laboratorymanagement.user.model.User;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ANALYSIS_RESULTS")
public class AnalysisResult {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_analysis")
    @SequenceGenerator(name = "seq_analysis", sequenceName = "SEQ_ANALYSIS", allocationSize = 1)
    private Long id;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "laboratory_id", nullable = false)
    private Laboratory laboratory;

    @NotBlank
    @Size(max = 120)
    @Column(name = "test_name", nullable = false)
    private String testName;

    @Size(max = 120)
    @Column(name = "result_value")
    private String resultValue;

    @Size(max = 50)
    private String units;

    @Size(max = 30)
    @Column(name = "status")
    private String status = "FINAL"; // DRAFT, FINAL, REVOKED

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Size(max = 500)
    @Column(name = "attachment_url")
    private String attachmentUrl;

    @Size(max = 1000)
    private String observations;
}
