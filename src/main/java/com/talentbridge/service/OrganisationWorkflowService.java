
package com.talentbridge.service;

import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.OrganisationWorkflow;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.repository.OrganisationRepository;
import com.talentbridge.repository.OrganisationWorkflowRepository;
import com.talentbridge.repository.WorkflowStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganisationWorkflowService {

    private final OrganisationWorkflowRepository workflowRepo;
    private final WorkflowStageRepository stageRepo;
    private final OrganisationRepository organisationRepo;

    @Transactional
    public OrganisationWorkflow creerWorkflow(Long organisationId, String nom, String description) {

        if (organisationId == null || organisationId <= 0 || nom == null || nom.isBlank()) {
            throw new BusinessRuleException("Les informations du workflow sont invalides");
        }

        Organisation organisation = organisationRepo.findById(organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation introuvable"));

        List<OrganisationWorkflow> workflows = workflowRepo.findByOrganisationId(organisationId);

        int max = 0;
        for (OrganisationWorkflow w : workflows) {
            if (w.getVersionNumber() > max) {
                max = w.getVersionNumber();
            }
        }
        int version = max + 1;

        OrganisationWorkflow workflow = new OrganisationWorkflow();
        workflow.setOrganisation(organisation);
        workflow.setNom(nom);
        workflow.setDescription(description);
        workflow.setVersionNumber(version);
        workflow.setActive(false);

        return workflowRepo.save(workflow);
    }





    public OrganisationWorkflow getWorkflowById(Long workflowId, Long organisationId) {

        if (workflowId == null || workflowId <= 0 || organisationId == null || organisationId <= 0) {
            throw new BusinessRuleException("Les identifiants du workflow sont invalides");
        }

        return workflowRepo.findByIdAndOrganisationId(workflowId, organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow introuvable"));
    }





    public List<OrganisationWorkflow> getWorkflowsByOrganisation(Long organisationId) {

        if (organisationId == null || organisationId <= 0) {
            throw new BusinessRuleException("L'id de l'organisation est invalide");
        }

        return workflowRepo.findByOrganisationId(organisationId);
    }



    @Transactional
    public WorkflowStage ajouterEtape( Long organisationId ,Long workflowId, String nom,
                                      WorkflowStageType stageType, Integer ordre) {

        OrganisationWorkflow workflow = getWorkflowById(workflowId, organisationId);

        if (workflow.isActive()) {
            throw new BusinessRuleException("Impossible de modifier un workflow actif");
        }

        if (nom == null || nom.isBlank() || stageType == null || ordre == null || ordre <= 0) {
            throw new BusinessRuleException("Les informations de l'étape sont invalides");
        }

        List<WorkflowStage> stages = stageRepo.findByWorkflow_IdOrderByOrdreAsc(workflowId);

        for (WorkflowStage stage : stages) {
            if (stage.getOrdre().equals(ordre)) {
                throw new BusinessRuleException("Une étape existe déjà avec cet ordre");
            }
        }

        WorkflowStage stage = new WorkflowStage();
        stage.setWorkflow(workflow);
        stage.setNom(nom);
        stage.setStageType(stageType);
        stage.setOrdre(ordre);

        return stageRepo.save(stage);
    }





    @Transactional
    public OrganisationWorkflow activerWorkflow( Long organisationId, Long workflowId) {

        OrganisationWorkflow workflow = getWorkflowById(workflowId, organisationId);
        List<WorkflowStage> etapes = stageRepo.findByWorkflow_IdOrderByOrdreAsc(workflowId);

        if (stageRepo.findByWorkflow_IdOrderByOrdreAsc(workflowId).isEmpty()) {
            throw new BusinessRuleException("Impossible d'activer un workflow sans étapes");

        }
        WorkflowStage derniereEtape = etapes.get(etapes.size() - 1);
        if (derniereEtape.getStageType() != WorkflowStageType.DECISION_FINALE) {
            throw new BusinessRuleException("La dernière étape du workflow doit être une décision finale");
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





    public List<WorkflowStage> getEtapes(Long workflowId, Long organisationId) {

        getWorkflowById(workflowId, organisationId);

        return stageRepo.findByWorkflow_IdOrderByOrdreAsc(workflowId);
    }
}
