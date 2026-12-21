
package com.talentbridge.service;

import com.talentbridge.entity.Application;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.InterviewStatut;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.EvaluationRepository;
import com.talentbridge.repository.InterviewRepository;
import com.talentbridge.repository.WorkflowStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationWorkflowProgressionService {

    private final ApplicationRepository appRepo;
    private final WorkflowStageRepository stageRepo;
    private final ApplicationWorkflowHistoriqueService historiqueService;
    private final InterviewRepository interviewRepo;
    private final EvaluationRepository evaluationRepo;





    @Transactional
    public Application passerEtapeSuivante(Long applicationId, Long organisationId,
                                           Utilisateur changedBy, String raison) {

        if (applicationId == null || applicationId <= 0) {
            throw new BusinessRuleException("L'id de la candidature est invalide");
        }

        if (organisationId == null || organisationId <= 0) {
            throw new BusinessRuleException("L'id de l'organisation est invalide");
        }

        if (changedBy == null) {
            throw new BusinessRuleException("L'id de l'utilisateur est invalide");
        }

        if (raison == null || raison.isBlank()) {
            throw new BusinessRuleException("La raison du changement d'étape est obligatoire");
        }

        Application application = appRepo.findByIdAndOrganisationId(applicationId, organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable"));

        if (application.getStatut() != ApplicationStatut.EN_ATTENTE) {
            throw new BusinessRuleException("Cette candidature est déjà clôturée");
        }

        WorkflowStage previousStage = application.getCurrentStage();

        if (previousStage == null) {
            throw new BusinessRuleException("La candidature ne possède aucune étape actuelle");
        }

        if (application.getWorkflow() == null || application.getWorkflow().getId() == null) {
            throw new BusinessRuleException("La candidature ne possède aucun workflow valide");
        }

        if (previousStage.getWorkflow() == null ||
                !application.getWorkflow().getId().equals(previousStage.getWorkflow().getId())) {
            throw new BusinessRuleException("L'étape actuelle n'appartient pas au workflow de la candidature");
        }

        List<WorkflowStage> stages = stageRepo.findByWorkflow_IdOrderByOrdreAsc(
                application.getWorkflow().getId());

        WorkflowStage nextStage = null;

        for (WorkflowStage stage : stages) {
            if (stage.getOrdre() > previousStage.getOrdre()) {
                nextStage = stage;
                break;
            }
        }

        if (nextStage == null) {
            throw new BusinessRuleException("Aucune étape suivante n'est disponible");
        }

        if (nextStage.getWorkflow() == null ||
                !application.getWorkflow().getId().equals(nextStage.getWorkflow().getId())) {
            throw new BusinessRuleException("L'étape suivante n'appartient pas au workflow de la candidature");
        }

        if (previousStage.getStageType() == WorkflowStageType.ENTRETIEN &&
                !interviewRepo.existsByApplication_IdAndWorkflowStage_IdAndStatut(
                        applicationId, previousStage.getId(),  InterviewStatut.COMPLETED)) {
            throw new BusinessRuleException("L'entretien doit être terminé avant de passer à l'étape suivante");
        }

        if (previousStage.getStageType() == WorkflowStageType.EVALUATION_TECHNIQUE &&
                !evaluationRepo.existsByApplication_IdAndWorkflowStage_Id(
                        applicationId, previousStage.getId())) {
            throw new BusinessRuleException("L'évaluation technique doit être enregistrée avant de passer à l'étape suivante");
        }

        application.setCurrentStage(nextStage);

        Application updatedApplication = appRepo.save(application);

        historiqueService.enregistrerChangementEtape(
                updatedApplication, previousStage, nextStage, changedBy, raison);

        return updatedApplication;
    }
}
