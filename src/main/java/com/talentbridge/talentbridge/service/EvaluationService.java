
package com.talentbridge.talentbridge.service;

import com.talentbridge.talentbridge.entity.Application;
import com.talentbridge.talentbridge.entity.Evaluation;
import com.talentbridge.talentbridge.entity.WorkflowStage;
import com.talentbridge.talentbridge.enums.ApplicationStatut;
import com.talentbridge.talentbridge.enums.Recommendation;
import com.talentbridge.talentbridge.enums.WorkflowStageType;
import com.talentbridge.talentbridge.exception.ObjectNotFound;
import com.talentbridge.talentbridge.exception.ParameterNotFound;
import com.talentbridge.talentbridge.exception.TransitionNotAllowed;
import com.talentbridge.talentbridge.repository.ApplicationRepository;
import com.talentbridge.talentbridge.repository.EvaluationRepository;
import com.talentbridge.talentbridge.repository.WorkflowStageRepository;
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

        Application application = appRepo.findById(evaluation.getApplication().getId())
                .orElseThrow(() -> new ObjectNotFound("Candidature introuvable"));

        if (application.getOrganisationId() == null || !application.getOrganisationId().equals(evaluation.getOrganisationId())) {
            throw new TransitionNotAllowed("Cette candidature n'appartient pas à cette organisation");
        }

        if (application.getStatut() != ApplicationStatut.EN_ATTENTE) {
            throw new TransitionNotAllowed("Cette candidature est déjà clôturée");
        }

        WorkflowStage stage = stageRepo.findById(evaluation.getWorkflowStage().getId())
                .orElseThrow(() -> new ObjectNotFound("Étape du workflow introuvable"));

        verifierEtapeEvaluation(application, stage);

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

        if (evaluationId == null || evaluationId <= 0 || organisationId == null || organisationId <= 0 || nouvellesInformations == null) {
            throw new ParameterNotFound("Les informations de modification sont invalides");
        }

        Evaluation evaluation = evaluationRepo.findByIdAndOrganisationId(evaluationId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Évaluation introuvable"));

        verifierEvaluation(nouvellesInformations);

        if (!organisationId.equals(nouvellesInformations.getOrganisationId()) ||
                !evaluation.getApplication().getId().equals(nouvellesInformations.getApplication().getId()) ||
                !evaluation.getWorkflowStage().getId().equals(nouvellesInformations.getWorkflowStage().getId())) {
            throw new TransitionNotAllowed("L'organisation, la candidature et l'étape d'une évaluation ne peuvent pas être modifiées");
        }

        if (evaluation.getApplication().getStatut() != ApplicationStatut.EN_ATTENTE ||
                evaluation.getApplication().getCurrentStage() == null ||
                !evaluation.getApplication().getCurrentStage().getId().equals(evaluation.getWorkflowStage().getId())) {
            throw new TransitionNotAllowed("Cette évaluation ne peut plus être modifiée car la candidature a changé d'étape ou est clôturée");
        }

        evaluation.setEvaluateurId(nouvellesInformations.getEvaluateurId());
        evaluation.setScoreTechnique(nouvellesInformations.getScoreTechnique());
        evaluation.setStrengths(nouvellesInformations.getStrengths());
        evaluation.setWeaknesses(nouvellesInformations.getWeaknesses());
        evaluation.setComments(nouvellesInformations.getComments());
        evaluation.setRecommendation(nouvellesInformations.getRecommendation());
        evaluation.setEvaluatedDate(LocalDateTime.now());

        return evaluationRepo.save(evaluation);
    }







    private void verifierEvaluation(Evaluation evaluation) {

        if (evaluation == null) {
            throw new ParameterNotFound("Les informations de l'évaluation sont obligatoires");
        }

        if (evaluation.getOrganisationId() == null || evaluation.getOrganisationId() <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est invalide");
        }

        if (evaluation.getApplication() == null || evaluation.getApplication().getId() == null) {
            throw new ParameterNotFound("La candidature est obligatoire");
        }

        if (evaluation.getWorkflowStage() == null || evaluation.getWorkflowStage().getId() == null) {
            throw new ParameterNotFound("L'étape du workflow est obligatoire");
        }

        if (evaluation.getEvaluateurId() == null || evaluation.getEvaluateurId() <= 0) {
            throw new ParameterNotFound("L'id de l'évaluateur est invalide");
        }

        if (evaluation.getScoreTechnique() == null ||
                evaluation.getScoreTechnique() < 0 || evaluation.getScoreTechnique() > 20) {
            throw new ParameterNotFound("Le score technique doit être compris entre 0 et 20");
        }

        if (evaluation.getRecommendation() == null) {
            throw new ParameterNotFound("La recommandation est obligatoire");
        }
    }







    private void verifierEtapeEvaluation(Application application, WorkflowStage stage) {

        if (application.getWorkflow() == null || application.getWorkflow().getId() == null ||
                stage.getWorkflow() == null || stage.getWorkflow().getId() == null ||
                !application.getWorkflow().getId().equals(stage.getWorkflow().getId())) {
            throw new TransitionNotAllowed("Cette étape n'appartient pas au workflow de la candidature");
        }

        if (stage.getStageType() != WorkflowStageType.EVALUATION_TECHNIQUE) {
            throw new TransitionNotAllowed("L'évaluation doit être associée à une étape de type EVALUATION_TECHNIQUE");
        }

        if (application.getCurrentStage() == null ||
                !application.getCurrentStage().getId().equals(stage.getId())) {
            throw new TransitionNotAllowed("L'évaluation doit être associée à l'étape actuelle de la candidature");
        }
    }







    public Evaluation getEvaluationById(Long evaluationId, Long organisationId) {

        if (evaluationId == null || evaluationId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les informations sont invalides");
        }

        return evaluationRepo.findByIdAndOrganisationId(evaluationId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Évaluation introuvable"));
    }







    public List<Evaluation> getEvaluationsByApplicationId(Long applicationId, Long organisationId) {

        if (applicationId == null || applicationId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les informations sont invalides");
        }

        return evaluationRepo.findByOrganisationIdAndApplication_Id(organisationId, applicationId);
    }






    public List<Evaluation> getEvaluationsByEvaluateurId(Long evaluateurId, Long organisationId) {

        if (evaluateurId == null || evaluateurId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les informations sont invalides");
        }

        return evaluationRepo.findByOrganisationIdAndEvaluateurId(organisationId, evaluateurId);
    }






    public List<Evaluation> getAllEvaluations(Long organisationId) {

        if (organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est invalide");
        }

        return evaluationRepo.findByOrganisationId(organisationId);
    }
}
