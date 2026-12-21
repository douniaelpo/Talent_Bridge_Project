package com.talentbridge.controller.web;

import com.talentbridge.dto.InterviewRequest;
import com.talentbridge.entity.*;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.enums.DecisionType;
import com.talentbridge.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static com.talentbridge.enums.RoleType.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/candidatures")
public class RecruteurCandidatureWebController {

    private final ApplicationService applicationService;
    private final ApplicationWorkflowProgressionService progressionService;
    private final ApplicationWorkflowHistoriqueService historiqueService;
    private final DecisionService decisionService;
    private final InterviewService interviewService;
    private final EvaluationService evaluationService;
    private final AvailabilityService availabilityService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String liste(@RequestParam(required = false) ApplicationStatut statut, Model model) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();

        if (statut == null) {
            model.addAttribute("candidatures", applicationService.getAllApplications(organisationId));
        } else {
            model.addAttribute("candidatures", applicationService.getApplicationsByStatut(organisationId, statut));
        }

        model.addAttribute("statut", statut);
        model.addAttribute("statuts", ApplicationStatut.values());
        return "recruteur/candidatures";
    }



    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, @RequestParam(required = false) Long evaluateurId,
                         @RequestParam(defaultValue = "60") int duree, Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        Long organisationId = appartenance.getOrganisation().getId();
        Application candidature = applicationService.getApplicationById(id, organisationId);

        InterviewRequest entretien = new InterviewRequest();
        entretien.setApplicationId(candidature.getId());
        entretien.setWorkflowStageId(candidature.getCurrentStage().getId());

        model.addAttribute("candidature", candidature);
        model.addAttribute("historique", historiqueService.getHistoriqueByApplicationId(id, organisationId));
        model.addAttribute("entretiens", interviewService.getInterviewsByApplicationId(id, organisationId));
        model.addAttribute("evaluations", evaluationService.getEvaluationsByApplicationId(id, organisationId));
        model.addAttribute("evaluateurs", interviewService.getEvaluateurs(appartenance.getOrganisation()));
        model.addAttribute("dispoCandidat", availabilityService.getDisponibilitesByOwner(
                candidature.getCandidat().getUtilisateur().getId(), AvailabilityOwnerType.CANDIDAT));
        model.addAttribute("entretien", entretien);
        model.addAttribute("decisions", DecisionType.values());
        model.addAttribute("evaluateurChoisi", evaluateurId);
        model.addAttribute("duree", duree);

        if (evaluateurId != null) {
            model.addAttribute("creneaux", interviewService.trouverCreneaux(id, organisationId, evaluateurId, duree));
        }
        return "recruteur/candidature-detail";
    }



    @PostMapping("/{id}/etape-suivante")
    public String etapeSuivante(@PathVariable Long id, @RequestParam String raison, RedirectAttributes redirect) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);

        try {
            progressionService.passerEtapeSuivante(id, appartenance.getOrganisation().getId(),
                    appartenance.getUtilisateur(), raison);
            redirect.addFlashAttribute("message", "La candidature est passee a l'etape suivante.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/candidatures/" + id;
    }



    @PostMapping("/{id}/decision")
    public String decision(@PathVariable Long id, @RequestParam DecisionType decisionType,
                           @RequestParam String raison, RedirectAttributes redirect) {
        try {
            Appartenance appartenance = utilisateurConnecte.getAppartenance(COMPANY_MANAGER);
            decisionService.prendreDecision(id, appartenance.getOrganisation().getId(),
                    appartenance.getUtilisateur(), decisionType, raison);
            redirect.addFlashAttribute("message", "Decision enregistree.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/candidatures/" + id;
    }



    @PostMapping("/{id}/entretiens")
    public String programmerEntretien(@PathVariable Long id, @ModelAttribute("entretien") InterviewRequest request,
                                      RedirectAttributes redirect) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);

        Application application = new Application();
        application.setId(id);

        WorkflowStage stage = new WorkflowStage();
        stage.setId(request.getWorkflowStageId());

        Utilisateur evaluateur = new Utilisateur();
        evaluateur.setId(request.getEvaluateurId());

        Interview interview = new Interview();
        interview.setOrganisation(appartenance.getOrganisation());
        interview.setApplication(application);
        interview.setWorkflowStage(stage);
        interview.setEvaluateur(evaluateur);
        interview.setRecruteur(appartenance.getUtilisateur());
        interview.setScheduledStart(request.getDate());
        interview.setHoraireInterview(request.getHoraireInterview());
        interview.setHoraireFin(request.getHoraireFin());
        interview.setLocalisation(request.getLocalisation());
        interview.setNotes(request.getNotes());

        try {
            interviewService.programmerInterview(interview);
            redirect.addFlashAttribute("message", "Entretien programme.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/candidatures/" + id;
    }
}
