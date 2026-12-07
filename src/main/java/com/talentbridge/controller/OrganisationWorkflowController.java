package com.talentbridge.controller;


import com.talentbridge.dto.EtapeRequest;
import com.talentbridge.dto.WorkflowRequest;
import com.talentbridge.entity.OrganisationWorkflow;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.service.OrganisationWorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/workflows")
public class OrganisationWorkflowController {
    private final OrganisationWorkflowService organisationService;

    @PostMapping
    public OrganisationWorkflow creerWorkflow(@RequestParam Long organisationId,
                                              @RequestBody WorkflowRequest request) {
        return organisationService.creerWorkflow(organisationId, request.getNom(), request.getDescription());
    }

    @GetMapping
    public List<OrganisationWorkflow> getWorkflows(@RequestParam Long organisationId) {
        return organisationService.getWorkflowsByOrganisation(organisationId);
    }

    @GetMapping("/{workflowId}")
    public OrganisationWorkflow getWorkflowById(@RequestParam Long organisationId,
                                                @PathVariable Long workflowId) {
        return organisationService.getWorkflowById( workflowId, organisationId);

    }

    @PostMapping("/{workflowId}/etape")
    public WorkflowStage ajouterEtape(@RequestParam Long organisationId, @PathVariable Long workflowId,
                                      @RequestBody EtapeRequest request) {
        return organisationService.ajouterEtape(organisationId, workflowId, request.getNom(),
                request.getStageType(), request.getOrdre());
    }

    @PutMapping("/{workflowId}/activer")
    public OrganisationWorkflow activerWorkflow(@RequestParam Long organisationId,
                                                @PathVariable Long workflowId) {

        return organisationService.activerWorkflow(organisationId, workflowId);
    }



}
