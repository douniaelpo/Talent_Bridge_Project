package com.talentbridge.entity;

import com.talentbridge.enums.ApplicationStatut;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@Table(name = "APPLICATION_WORKFLOW_HISTORIQUES")
public class ApplicationWorkflowHistorique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organisation_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Organisation organisation;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private Utilisateur changedBy;

    @Column(name = "raison")
    private String raison;

    @Column(name = "changed_date", nullable = false)
    private LocalDateTime changedDate;
}
