package com.talentbridge.entity;

import com.talentbridge.enums.ApplicationStatut;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "APPLICATION_WORKFLOW_HISTORIQUE")
public class ApplicationWorkflowHistorique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organisation_id", nullable = false)
    private Long organisationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_stage_id")
    private WorkflowStage previousStage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_stage_id", nullable = false)
    private WorkflowStage newStage;


    @Enumerated(EnumType.STRING)
    @Column(name = "statut")
    private ApplicationStatut statut;

    @Column(name = "changed_by")
    private Long changedBy;

    @Column(name = "raison")
    private String raison;

    @Column(name = "changed_date", nullable = false)
    private LocalDateTime changedDate;
}
