package com.talentbridge.controller.web;

import com.talentbridge.dto.EvaluationRequest;
import com.talentbridge.entity.*;
import com.talentbridge.enums.Recommendation;
import com.talentbridge.service.ApplicationService;
import com.talentbridge.service.EvaluationService;
import com.talentbridge.service.InterviewService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

import static com.talentbridge.service.UtilisateurConnecte.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/evaluateur")
public class EvaluateurWebController {

    private final InterviewService interviewService;
    private final EvaluationService evaluationService;
    private final ApplicationService applicationService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping("/entretiens")
    public String mesEntretiens(Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(EVALUATEUR);

        List<Interview> mesEntretiens = new ArrayList<>();
        for (Interview interview : interviewService.getAllInterviews(appartenance.getOrganisation().getId())) {
            if (interview.getEvaluateur().getId().equals(appartenance.getUtilisateur().getId())) {
                mesEntretiens.add(interview);
            }
        }

        model.addAttribute("entretiens", mesEntretiens);
        return "evaluateur/entretiens";
    }



    @PostMapping("/entretiens/{id}/terminer")
    public String terminer(@PathVariable Long id, RedirectAttributes redirect) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(EVALUATEUR);

        try {
            interviewService.terminerInterview(id, appartenance.getOrganisation().getId());
            redirect.addFlashAttribute("message", "Entretien termine.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/evaluateur/entretiens";
    }



    @GetMapping("/evaluations")
    public String mesEvaluations(Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(EVALUATEUR);
        model.addAttribute("evaluations", evaluationService.getEvaluationsByEvaluateurId(
                appartenance.getUtilisateur().getId(), appartenance.getOrganisation().getId()));
        return "evaluateur/evaluations";
    }



    @GetMapping("/evaluations/nouvelle")
    public String nouvelleEvaluation(@RequestParam Long applicationId, Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(EVALUATEUR);
        Application candidature = applicationService.getApplicationById(applicationId, appartenance.getOrganisation().getId());

        EvaluationRequest evaluation = new EvaluationRequest();
        evaluation.setApplicationId(candidature.getId());
        evaluation.setWorkflowStageId(candidature.getCurrentStage().getId());

        model.addAttribute("candidature", candidature);
        model.addAttribute("evaluation", evaluation);
        model.addAttribute("recommandations", Recommendation.values());
        return "evaluateur/evaluation-form";
    }



    @PostMapping("/evaluations")
    public String enregistrer(@ModelAttribute("evaluation") EvaluationRequest request, RedirectAttributes redirect) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(EVALUATEUR);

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

        try {
            evaluationService.enregistrerEvaluation(evaluation);
            redirect.addFlashAttribute("message", "Evaluation enregistree.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/evaluateur/evaluations/nouvelle?applicationId=" + request.getApplicationId();
        }
        return "redirect:/evaluateur/evaluations";
    }
}
