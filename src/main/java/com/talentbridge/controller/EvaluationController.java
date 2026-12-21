package com.talentbridge.controller;


import com.talentbridge.dto.EvaluationRequest;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.Evaluation;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.service.EvaluationService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/evaluations")
public class EvaluationController {
    private final EvaluationService evaluationService;
    private final UtilisateurConnecte utilisateurConnecte;

    @PostMapping
    public Evaluation enregistrerEvaluation(@RequestBody EvaluationRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(EVALUATOR);
        return evaluationService.enregistrerEvaluation(creerEvaluation(appartenance, request));
    }

    @PutMapping("/{evaluationId}")
    public Evaluation modifierEvaluation(@PathVariable Long evaluationId, @RequestBody EvaluationRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(EVALUATOR);
        return evaluationService.modifierEvaluation(evaluationId, appartenance.getOrganisation().getId(),
                creerEvaluation(appartenance, request));
    }

    @GetMapping("/{evaluationId}")
    public Evaluation getEvaluationById(@PathVariable Long evaluationId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, EVALUATOR)
                .getOrganisation().getId();
        return evaluationService.getEvaluationById(evaluationId, organisationId);
    }

    @GetMapping
    public List<Evaluation> getAllEvaluations() {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        return evaluationService.getAllEvaluations(organisationId);
    }

    @GetMapping("/application/{applicationId}")
    public List<Evaluation> getEvaluationsByApplication(@PathVariable Long applicationId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, EVALUATOR)
                .getOrganisation().getId();
        return evaluationService.getEvaluationsByApplicationId(applicationId, organisationId);
    }

    @GetMapping("/mes-evaluations")
    public List<Evaluation> getMesEvaluations() {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(EVALUATOR);
        return evaluationService.getEvaluationsByEvaluateurId(appartenance.getUtilisateur().getId(),
                appartenance.getOrganisation().getId());
    }

    private Evaluation creerEvaluation(Appartenance appartenance, EvaluationRequest request) {
        Application application = new Application();
        application.setId(request.getApplicationId());

        WorkflowStage stage = new WorkflowStage();
        stage.setId(request.getWorkflowStageId());

        Evaluation evaluation = new Evaluation();
        evaluation.setOrganisation(appartenance.getOrganisation());
        evaluation.setApplication(application);
        evaluation.setWorkflowStage(stage);
        evaluation.setEvaluateur(appartenance.getUtilisateur());
        evaluation.setScoreTechnique(request.getScoreTechnique());
        evaluation.setRecommendation(request.getRecommendation());
        evaluation.setStrengths(request.getStrengths());
        evaluation.setWeaknesses(request.getWeaknesses());
        evaluation.setComments(request.getComments());

        return evaluation;
    }



}
