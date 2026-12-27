
package com.talentbridge.entity;

import com.talentbridge.entity.Application;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.InterviewStatut;
import com.talentbridge.enums.Recommendation;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organisation_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Organisation organisation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_stage_id", nullable = false)
    private WorkflowStage workflowStage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluateur_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private Utilisateur evaluateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recruteur_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private Utilisateur recruteur;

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

    @Column(length = 2000)
    private String compteRendu;

    @Enumerated(EnumType.STRING)
    private Recommendation avis;
}
