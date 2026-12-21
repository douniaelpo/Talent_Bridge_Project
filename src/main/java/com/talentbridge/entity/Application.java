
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
@Table(name = "APPLICATIONS")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organisation_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Organisation organisation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidat_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "utilisateur", "organisation"})
    private CandidateProfile candidat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offre_version_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JobOfferVersion offreVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private OrganisationWorkflow workflow;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_stage_id", nullable = false)
    private WorkflowStage currentStage;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private ApplicationStatut statut = ApplicationStatut.EN_ATTENTE;

    @Column(name = "source")
    private String source;

    @Column(name = "application_date", nullable = false)
    private LocalDateTime applicationDate;

    @Column(name = "anonymise")
    private boolean anonymise = false;
}
