
package com.talentbridge.talentbridge.entity;

import com.talentbridge.talentbridge.entity.Application;
import com.talentbridge.talentbridge.entity.WorkflowStage;
import com.talentbridge.talentbridge.enums.Recommendation;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "EVALUATIONS",
        uniqueConstraints = { @UniqueConstraint(columnNames = {"application_id", "workflow_stage_id"}) }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organisation_id", nullable = false)
    private Long organisationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_stage_id", nullable = false)
    private WorkflowStage workflowStage;

    @Column(name = "evaluateur_id", nullable = false)
    private Long evaluateurId;

    @Column(nullable = false)
    private Double scoreTechnique;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Recommendation recommendation;

    @Column(length = 2000)
    private String strengths;

    @Column(length = 2000)
    private String weaknesses;

    @Column(length = 2000)
    private String comments;


    @Column(name = "evaluated_date", nullable = false)
    private LocalDateTime evaluatedDate;
}
