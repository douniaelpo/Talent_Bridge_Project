package com.talentbridge.controller;


import com.talentbridge.dto.ApplicationRequest;
import com.talentbridge.dto.DecisionRequest;
import com.talentbridge.dto.EtapeSuivanteRequest;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.ApplicationWorkflowHistorique;
import com.talentbridge.entity.Decision;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.service.ApplicationService;
import com.talentbridge.service.ApplicationWorkflowHistoriqueService;
import com.talentbridge.service.ApplicationWorkflowProgressionService;
import com.talentbridge.service.DecisionService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/applications")
public class ApplicationController {
    private final ApplicationService applicationService;
    private final ApplicationWorkflowProgressionService progressionService;
    private final ApplicationWorkflowHistoriqueService historiqueService;
    private final DecisionService decisionService;
    private final UtilisateurConnecte utilisateurConnecte;

    @PostMapping
    public Application createApplication(@RequestBody ApplicationRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDATE);
        return applicationService.createApplication(appartenance.getUtilisateur(),
                request.getOffreVersionId(), request.getSource());
    }

    @GetMapping("/mes-candidatures")
    public List<Application> getMesCandidatures() {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(CANDIDATE);
        return applicationService.getMesCandidatures(appartenance.getUtilisateur());
    }

    @GetMapping
    public List<Application> getAllApplications() {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        return applicationService.getAllApplications(organisationId);
    }

    @GetMapping("/{applicationId}")
    public Application getApplicationById(@PathVariable Long applicationId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, EVALUATOR)
                .getOrganisation().getId();
        return applicationService.getApplicationById(applicationId, organisationId);
    }

    @GetMapping("/candidat/{candidatId}")
    public List<Application> getApplicationsByCandidat(@PathVariable Long candidatId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        return applicationService.getApplicationsByCandidatId(organisationId, candidatId);
    }

    @GetMapping("/statut/{statut}")
    public List<Application> getApplicationsByStatut(@PathVariable ApplicationStatut statut) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        return applicationService.getApplicationsByStatut(organisationId, statut);
    }

    @PutMapping("/{applicationId}")
    public Application updateApplication(@PathVariable Long applicationId, @RequestBody ApplicationRequest request) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();

        Application application = new Application();
        application.setSource(request.getSource());

        return applicationService.updateApplication(applicationId, organisationId, application);
    }

    @PutMapping("/{applicationId}/etape-suivante")
    public Application passerEtapeSuivante(@PathVariable Long applicationId,
                                           @RequestBody EtapeSuivanteRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        return progressionService.passerEtapeSuivante(applicationId, appartenance.getOrganisation().getId(),
                appartenance.getUtilisateur(), request.getRaison());
    }

    @GetMapping("/{applicationId}/historique")
    public List<ApplicationWorkflowHistorique> getHistorique(@PathVariable Long applicationId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, EVALUATOR)
                .getOrganisation().getId();
        return historiqueService.getHistoriqueByApplicationId(applicationId, organisationId);
    }

    @PostMapping("/{applicationId}/decision")
    public Decision prendreDecision(@PathVariable Long applicationId, @RequestBody DecisionRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        return decisionService.prendreDecision(applicationId, appartenance.getOrganisation().getId(),
                appartenance.getUtilisateur(), appartenance.getRole(), request.getDecisionType(), request.getRaison());
    }



}
