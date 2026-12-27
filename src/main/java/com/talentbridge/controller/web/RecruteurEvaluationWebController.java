package com.talentbridge.controller.web;

import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Evaluation;
import com.talentbridge.service.EvaluationService;
import com.talentbridge.service.InterviewService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.talentbridge.enums.RoleType.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/evaluations")
public class RecruteurEvaluationWebController {

    private final EvaluationService evaluationService;
    private final InterviewService interviewService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String liste(@RequestParam(required = false) Long candidatId, @RequestParam(required = false) Long evaluateurId,
                        Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);

        List<Evaluation> evaluations = new ArrayList<>();
        Map<Long, String> candidats = new LinkedHashMap<>();

        for (Evaluation ev : evaluationService.getAllEvaluations(appartenance.getOrganisation().getId())) {
            if (!ev.getApplication().isAnonymise()) {
                candidats.put(ev.getApplication().getCandidat().getId(),
                        ev.getApplication().getCandidat().getUtilisateur().getPrenom() + " " + ev.getApplication().getCandidat().getUtilisateur().getNom());
            }
            if ((candidatId == null || ev.getApplication().getCandidat().getId().equals(candidatId))
                    && (evaluateurId == null || ev.getEvaluateur().getId().equals(evaluateurId))) {
                evaluations.add(ev);
            }
        }

        model.addAttribute("evaluations", evaluations);
        model.addAttribute("candidats", candidats);
        model.addAttribute("evaluateurs", interviewService.getEvaluateurs(appartenance.getOrganisation()));
        model.addAttribute("candidatId", candidatId);
        model.addAttribute("evaluateurId", evaluateurId);
        return "recruteur/evaluations";
    }



    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        model.addAttribute("evaluation", evaluationService.getEvaluationById(id, organisationId));
        model.addAttribute("retour", "/recruteur/evaluations");
        return "detail/evaluation";
    }
}
