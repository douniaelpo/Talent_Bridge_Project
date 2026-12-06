
package com.talentbridge.talentbridge.entity;

import com.talentbridge.talentbridge.entity.Application;
import com.talentbridge.talentbridge.entity.WorkflowStage;
import com.talentbridge.talentbridge.enums.InterviewStatut;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "INTERVIEWS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Interview {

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

    @Column(name = "recruteur_id")
    private Long recruteurId;

    @Column(name = "date_interview", nullable = false)
    private LocalDate scheduledStart;

    @Column(name = "horaire_interview", nullable = false)
    private LocalTime horaireInterview;

    @Column(name = "horaire_fin", nullable = false)
    private LocalTime horaireFin;

    private String localisation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InterviewStatut statut;

    @Column(length = 2000)
    private String notes;
}
