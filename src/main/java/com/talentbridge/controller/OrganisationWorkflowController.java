package com.talentbridge.controller;


import com.talentbridge.entity.OrganisationWorkflow;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.service.OrganisationWorkflowService;
import jakarta.websocket.server.PathParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor

@RestController
@RequestMapping("/api/v1/workflows")
public class OrganisationWorkflowController {
    private final OrganisationWorkflowService organisationService;

    @PostMapping
    public OrganisationWorkflow creerWorkflow(@RequestParam Long organisationId, @RequestParam String nom,
                                              @RequestParam String description) {
        return organisationService.creerWorkflow(organisationId, nom, description);
    }

    @GetMapping
    public List<OrganisationWorkflow> getWorkflows(@RequestParam Long organisationId) {
        return organisationService.getWorkflowsByOrganisation(organisationId);
    }

    @GetMapping("/{workflowId}")
    public OrganisationWorkflow getWorkflowById(@RequestParam Long organisationId,
                                                @PathVariable Long workflowId) {
        return organisationService.getWorkflowById(organisationId, workflowId);

    }

    @PostMapping("/{workflowId}/etape")
    public WorkflowStage ajouterEtape(@RequestParam Long organisationId, @PathVariable Long workflowId,
                                      @RequestParam String nom, @RequestParam WorkflowStageType stageType,
                                      @RequestParam Integer ordre) {
        return organisationService.ajouterEtape(organisationId, workflowId, nom, stageType, ordre);
    }

    @PutMapping("/{workflowId}/activer")
    public OrganisationWorkflow activerWorkflow(@RequestParam Long organisationId,
                                                @PathVariable Long workflowId) {
        return organisationService.activerWorkflow(organisationId, workflowId);
    }



}
