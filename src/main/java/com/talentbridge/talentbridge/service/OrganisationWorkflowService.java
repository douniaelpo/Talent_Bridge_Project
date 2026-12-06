
package com.talentbridge.talentbridge.service;

import com.talentbridge.talentbridge.entity.OrganisationWorkflow;
import com.talentbridge.talentbridge.entity.WorkflowStage;
import com.talentbridge.talentbridge.enums.WorkflowStageType;
import com.talentbridge.talentbridge.exception.ObjectNotFound;
import com.talentbridge.talentbridge.exception.ParameterNotFound;
import com.talentbridge.talentbridge.exception.TransitionNotAllowed;
import com.talentbridge.talentbridge.repository.OrganisationWorkflowRepository;
import com.talentbridge.talentbridge.repository.WorkflowStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganisationWorkflowService {

    private final OrganisationWorkflowRepository workflowRepo;
    private final WorkflowStageRepository stageRepo;

    @Transactional
    public OrganisationWorkflow creerWorkflow(Long organisationId, String nom, String description) {

        if (organisationId == null || organisationId <= 0 || nom == null || nom.isBlank()) {
            throw new ParameterNotFound("Les informations du workflow sont invalides");
        }

        List<OrganisationWorkflow> workflows = workflowRepo.findByOrganisationId(organisationId);

        int version = workflows.stream()
                .mapToInt(OrganisationWorkflow::getVersionNumber)
                .max()
                .orElse(0) + 1;

        OrganisationWorkflow workflow = new OrganisationWorkflow();
        workflow.setOrganisationId(organisationId);
        workflow.setNom(nom);
        workflow.setDescription(description);
        workflow.setVersionNumber(version);
        workflow.setActive(false);

        return workflowRepo.save(workflow);
    }





    public OrganisationWorkflow getWorkflowById(Long workflowId, Long organisationId) {

        if (workflowId == null || workflowId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les identifiants du workflow sont invalides");
        }

        return workflowRepo.findByIdAndOrganisationId(workflowId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Workflow introuvable"));
    }





    public List<OrganisationWorkflow> getWorkflowsByOrganisation(Long organisationId) {

        if (organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est invalide");
        }

        return workflowRepo.findByOrganisationId(organisationId);
    }



    @Transactional
    public WorkflowStage ajouterEtape(Long workflowId, Long organisationId, String nom,
                                      WorkflowStageType stageType, Integer ordre) {

        OrganisationWorkflow workflow = getWorkflowById(workflowId, organisationId);

        if (workflow.isActive()) {
            throw new TransitionNotAllowed("Impossible de modifier un workflow actif");
        }

        if (nom == null || nom.isBlank() || stageType == null || ordre == null || ordre <= 0) {
            throw new ParameterNotFound("Les informations de l'étape sont invalides");
        }

        List<WorkflowStage> stages = stageRepo.findByWorkflow_IdOrderByOrdreAsc(workflowId);

        if (stages.stream().anyMatch(stage -> stage.getOrdre().equals(ordre))) {
            throw new TransitionNotAllowed("Une étape existe déjà avec cet ordre");
        }

        WorkflowStage stage = new WorkflowStage();
        stage.setWorkflow(workflow);
        stage.setNom(nom);
        stage.setStageType(stageType);
        stage.setOrdre(ordre);

        return stageRepo.save(stage);
    }





    @Transactional
    public OrganisationWorkflow activerWorkflow(Long workflowId, Long organisationId) {

        OrganisationWorkflow workflow = getWorkflowById(workflowId, organisationId);

        if (stageRepo.findByWorkflow_IdOrderByOrdreAsc(workflowId).isEmpty()) {
            throw new TransitionNotAllowed("Impossible d'activer un workflow sans étapes");
        }

        List<OrganisationWorkflow> workflows = workflowRepo.findByOrganisationId(organisationId);

        for (OrganisationWorkflow autreWorkflow : workflows) {
            if (autreWorkflow.isActive() && !autreWorkflow.getId().equals(workflowId)) {
                autreWorkflow.setActive(false);
                workflowRepo.save(autreWorkflow);
            }
        }

        workflow.setActive(true);
        return workflowRepo.save(workflow);
    }
}
