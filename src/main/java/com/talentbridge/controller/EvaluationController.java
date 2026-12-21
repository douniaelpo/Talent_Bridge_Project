package com.talentbridge.controller;


import com.talentbridge.dto.EvaluationRequest;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.Evaluation;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/evaluations")
public class EvaluationController {
    private final EvaluationService evaluationService;

    @PostMapping
    public Evaluation enregistrerEvaluation(@RequestParam Long organisationId,
                                            @RequestBody EvaluationRequest request) {
        return evaluationService.enregistrerEvaluation(creerEvaluation(organisationId, request));
    }

    @PutMapping("/{evaluationId}")
    public Evaluation modifierEvaluation(@RequestParam Long organisationId, @PathVariable Long evaluationId,
                                         @RequestBody EvaluationRequest request) {
        return evaluationService.modifierEvaluation(evaluationId, organisationId,
                creerEvaluation(organisationId, request));
    }

    @GetMapping("/{evaluationId}")
    public Evaluation getEvaluationById(@RequestParam Long organisationId, @PathVariable Long evaluationId) {
        return evaluationService.getEvaluationById(evaluationId, organisationId);
    }

    @GetMapping
    public List<Evaluation> getAllEvaluations(@RequestParam Long organisationId) {
        return evaluationService.getAllEvaluations(organisationId);
    }

    @GetMapping("/application/{applicationId}")
    public List<Evaluation> getEvaluationsByApplication(@RequestParam Long organisationId,
                                                        @PathVariable Long applicationId) {
        return evaluationService.getEvaluationsByApplicationId(applicationId, organisationId);
    }

    @GetMapping("/evaluateur/{evaluateurId}")
    public List<Evaluation> getEvaluationsByEvaluateur(@RequestParam Long organisationId,
                                                       @PathVariable Long evaluateurId) {
        return evaluationService.getEvaluationsByEvaluateurId(evaluateurId, organisationId);
    }

    private Evaluation creerEvaluation(Long organisationId, EvaluationRequest request) {
        Application application = new Application();
        application.setId(request.getApplicationId());

        WorkflowStage stage = new WorkflowStage();
        stage.setId(request.getWorkflowStageId());

        Evaluation evaluation = new Evaluation();
        evaluation.setOrganisationId(organisationId);
        evaluation.setApplication(application);
        evaluation.setWorkflowStage(stage);
        evaluation.setEvaluateurId(request.getEvaluateurId());
        evaluation.setScoreTechnique(request.getScoreTechnique());
        evaluation.setRecommendation(request.getRecommendation());
        evaluation.setStrengths(request.getStrengths());
        evaluation.setWeaknesses(request.getWeaknesses());
        evaluation.setComments(request.getComments());

        return evaluation;
    }



}
