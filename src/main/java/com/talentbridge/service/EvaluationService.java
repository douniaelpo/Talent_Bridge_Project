package com.talentbridge.service;

import com.talentbridge.entity.Application;
import com.talentbridge.entity.Evaluation;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.exception.ObjectNotFound;
import com.talentbridge.exception.ParameterNotFound;
import com.talentbridge.exception.TransitionNotAllowed;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.EvaluationRepository;
import com.talentbridge.repository.WorkflowStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationRepository evaluationRepo;
    private final ApplicationRepository appRepo;
    private final WorkflowStageRepository stageRepo;

    @Transactional
    public Evaluation enregistrerEvaluation(Evaluation evaluation) {
        verifierEvaluation(evaluation);

        // Cherche la candidature DANS l'organisation : une autre organisation reçoit "introuvable"
        Application application = appRepo.findByIdAndOrganisationId(
                        evaluation.getApplication().getId(), evaluation.getOrganisationId())
                .orElseThrow(() -> new ObjectNotFound("Candidature introuvable"));

        if (evaluation.getWorkflowStage() == null || evaluation.getWorkflowStage().getId() == null) {
            throw new ParameterNotFound("L'étape du workflow est obligatoire");
        }
        WorkflowStage stage = stageRepo.findById(evaluation.getWorkflowStage().getId())
                .orElseThrow(() -> new ObjectNotFound("Étape du workflow introuvable"));

        verifierCandidatureEtEtape(application, stage);

        if (evaluationRepo.existsByApplication_IdAndWorkflowStage_Id(application.getId(), stage.getId())) {
            throw new TransitionNotAllowed("Une évaluation existe déjà pour cette étape");
        }

        evaluation.setApplication(application);
        evaluation.setWorkflowStage(stage);
        evaluation.setEvaluatedDate(LocalDateTime.now());
        return evaluationRepo.save(evaluation);
    }

    @Transactional
    public Evaluation modifierEvaluation(Long evaluationId, Long organisationId, Evaluation nouvellesInformations) {
        Evaluation evaluation = getEvaluationById(evaluationId, organisationId);
        verifierEvaluation(nouvellesInformations);

        // On ne peut modifier que tant que la candidature est encore à cette étape
        verifierCandidatureEtEtape(evaluation.getApplication(), evaluation.getWorkflowStage());

        evaluation.setScoreTechnique(nouvellesInformations.getScoreTechnique());
        evaluation.setRecommendation(nouvellesInformations.getRecommendation());
        evaluation.setStrengths(nouvellesInformations.getStrengths());
        evaluation.setWeaknesses(nouvellesInformations.getWeaknesses());
        evaluation.setComments(nouvellesInformations.getComments());
        evaluation.setEvaluatedDate(LocalDateTime.now());
        return evaluationRepo.save(evaluation);
    }

    public Evaluation getEvaluationById(Long evaluationId, Long organisationId) {
        return evaluationRepo.findByIdAndOrganisationId(evaluationId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Évaluation introuvable"));
    }

    public List<Evaluation> getEvaluationsByApplicationId(Long applicationId, Long organisationId) {
        return evaluationRepo.findByOrganisationIdAndApplication_Id(organisationId, applicationId);
    }

    public List<Evaluation> getEvaluationsByEvaluateurId(Long evaluateurId, Long organisationId) {
        return evaluationRepo.findByOrganisationIdAndEvaluateurId(organisationId, evaluateurId);
    }

    public List<Evaluation> getAllEvaluations(Long organisationId) {
        return evaluationRepo.findByOrganisationId(organisationId);
    }

    // ----------------- méthodes privées -----------------

    private void verifierEvaluation(Evaluation evaluation) {
        if (evaluation.getEvaluateurId() == null) {
            throw new ParameterNotFound("L'évaluateur est obligatoire");
        }
        if (evaluation.getScoreTechnique() == null
                || evaluation.getScoreTechnique() < 0 || evaluation.getScoreTechnique() > 20) {
            throw new ParameterNotFound("Le score technique doit être compris entre 0 et 20");
        }
        if (evaluation.getRecommendation() == null) {
            throw new ParameterNotFound("La recommandation est obligatoire");
        }
    }



    private void verifierCandidatureEtEtape(Application application, WorkflowStage stage) {
        if (application.getStatut() != ApplicationStatut.EN_ATTENTE) {
            throw new TransitionNotAllowed("Cette candidature est déjà clôturée");
        }
        if (stage.getStageType() != WorkflowStageType.EVALUATION_TECHNIQUE) {
            throw new TransitionNotAllowed("L'évaluation doit être associée à une étape de type EVALUATION_TECHNIQUE");
        }
        if (!application.getCurrentStage().getId().equals(stage.getId())) {
            throw new TransitionNotAllowed("L'évaluation doit être associée à l'étape actuelle de la candidature");
        }
    }
}
