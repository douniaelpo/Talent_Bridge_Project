package com.talentbridge.controller;


import com.talentbridge.dto.EtapeRequest;
import com.talentbridge.dto.WorkflowRequest;
import com.talentbridge.entity.OrganisationWorkflow;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.service.OrganisationWorkflowService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.service.UtilisateurConnecte.*;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/workflows")
public class OrganisationWorkflowController {
    private final OrganisationWorkflowService organisationService;
    private final UtilisateurConnecte utilisateurConnecte;

    @PostMapping
    public OrganisationWorkflow creerWorkflow(@RequestBody WorkflowRequest request) {
        Long organisationId = utilisateurConnecte.getAppartenance(MANAGER, ADMIN).getOrganisation().getId();
        return organisationService.creerWorkflow(organisationId, request.getNom(), request.getDescription());
    }

    @GetMapping
    public List<OrganisationWorkflow> getWorkflows() {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUTEUR, MANAGER, ADMIN).getOrganisation().getId();
        return organisationService.getWorkflowsByOrganisation(organisationId);
    }

    @GetMapping("/{workflowId}")
    public OrganisationWorkflow getWorkflowById(@PathVariable Long workflowId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUTEUR, MANAGER, ADMIN).getOrganisation().getId();
        return organisationService.getWorkflowById( workflowId, organisationId);

    }

    @PostMapping("/{workflowId}/etape")
    public WorkflowStage ajouterEtape(@PathVariable Long workflowId, @RequestBody EtapeRequest request) {
        Long organisationId = utilisateurConnecte.getAppartenance(MANAGER, ADMIN).getOrganisation().getId();
        return organisationService.ajouterEtape(organisationId, workflowId, request.getNom(),
                request.getStageType(), request.getOrdre());
    }

    @PutMapping("/{workflowId}/activer")
    public OrganisationWorkflow activerWorkflow(@PathVariable Long workflowId) {
        Long organisationId = utilisateurConnecte.getAppartenance(MANAGER, ADMIN).getOrganisation().getId();
        return organisationService.activerWorkflow(organisationId, workflowId);
    }



}
