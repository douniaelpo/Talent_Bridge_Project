package com.talentbridge.controller;


import com.talentbridge.dto.ApplicationRequest;
import com.talentbridge.dto.DecisionRequest;
import com.talentbridge.dto.EtapeSuivanteRequest;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.ApplicationWorkflowHistorique;
import com.talentbridge.entity.Decision;
import com.talentbridge.entity.OrganisationWorkflow;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.service.ApplicationService;
import com.talentbridge.service.ApplicationWorkflowHistoriqueService;
import com.talentbridge.service.ApplicationWorkflowProgressionService;
import com.talentbridge.service.DecisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/applications")
public class ApplicationController {
    private final ApplicationService applicationService;
    private final ApplicationWorkflowProgressionService progressionService;
    private final ApplicationWorkflowHistoriqueService historiqueService;
    private final DecisionService decisionService;

    @PostMapping
    public Application createApplication(@RequestParam Long organisationId,
                                         @RequestBody ApplicationRequest request) {
        OrganisationWorkflow workflow = new OrganisationWorkflow();
        workflow.setId(request.getWorkflowId());

        Application application = new Application();
        application.setOrganisationId(organisationId);
        application.setCandidatId(request.getCandidatId());
        application.setOffreVersionId(request.getOffreVersionId());
        application.setWorkflow(workflow);
        application.setSource(request.getSource());

        return applicationService.createApplication(application);
    }

    @GetMapping
    public List<Application> getAllApplications(@RequestParam Long organisationId) {
        return applicationService.getAllApplications(organisationId);
    }

    @GetMapping("/{applicationId}")
    public Application getApplicationById(@RequestParam Long organisationId,
                                          @PathVariable Long applicationId) {
        return applicationService.getApplicationById(applicationId, organisationId);
    }

    @GetMapping("/candidat/{candidatId}")
    public List<Application> getApplicationsByCandidat(@RequestParam Long organisationId,
                                                       @PathVariable Long candidatId) {
        return applicationService.getApplicationsByCandidatId(organisationId, candidatId);
    }

    @GetMapping("/statut/{statut}")
    public List<Application> getApplicationsByStatut(@RequestParam Long organisationId,
                                                     @PathVariable ApplicationStatut statut) {
        return applicationService.getApplicationsByStatut(organisationId, statut);
    }

    @PutMapping("/{applicationId}")
    public Application updateApplication(@RequestParam Long organisationId, @PathVariable Long applicationId,
                                         @RequestBody ApplicationRequest request) {
        Application application = new Application();
        application.setSource(request.getSource());

        return applicationService.updateApplication(applicationId, organisationId, application);
    }

    @PutMapping("/{applicationId}/etape-suivante")
    public Application passerEtapeSuivante(@RequestParam Long organisationId, @PathVariable Long applicationId,
                                           @RequestBody EtapeSuivanteRequest request) {
        return progressionService.passerEtapeSuivante(applicationId, organisationId,
                request.getChangedBy(), request.getRaison());
    }

    @GetMapping("/{applicationId}/historique")
    public List<ApplicationWorkflowHistorique> getHistorique(@RequestParam Long organisationId,
                                                             @PathVariable Long applicationId) {
        return historiqueService.getHistoriqueByApplicationId(applicationId, organisationId);
    }

    @PostMapping("/{applicationId}/decision")
    public Decision prendreDecision(@RequestParam Long organisationId, @PathVariable Long applicationId,
                                    @RequestBody DecisionRequest request) {
        return decisionService.prendreDecision(applicationId, organisationId, request.getDecidedBy(),
                request.getDecisionType(), request.getRaison());
    }



}
