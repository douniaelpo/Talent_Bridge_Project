package com.talentbridge.controller.web;

import com.talentbridge.dto.InterviewRequest;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Interview;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.enums.InterviewStatut;
import com.talentbridge.service.InterviewService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.talentbridge.enums.RoleType.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/entretiens")
public class RecruteurEntretienWebController {

    private final InterviewService interviewService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String liste(@RequestParam(required = false) Long candidatId, @RequestParam(required = false) Long evaluateurId,
                        @RequestParam(required = false) InterviewStatut statut, Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);

        List<Interview> tous = interviewService.getAllInterviews(appartenance.getOrganisation().getId());
        List<Interview> entretiens = new ArrayList<>();
        Map<Long, String> candidats = new LinkedHashMap<>();

        for (Interview i : tous) {
            if (!i.getApplication().isAnonymise()) {
                candidats.put(i.getApplication().getCandidat().getId(),
                        i.getApplication().getCandidat().getUtilisateur().getPrenom() + " " + i.getApplication().getCandidat().getUtilisateur().getNom());
            }
            if ((candidatId == null || i.getApplication().getCandidat().getId().equals(candidatId))
                    && (evaluateurId == null || i.getEvaluateur().getId().equals(evaluateurId))
                    && (statut == null || i.getStatut() == statut)) {
                entretiens.add(i);
            }
        }

        model.addAttribute("entretiens", entretiens);
        model.addAttribute("candidats", candidats);
        model.addAttribute("evaluateurs", interviewService.getEvaluateurs(appartenance.getOrganisation()));
        model.addAttribute("statuts", InterviewStatut.values());
        model.addAttribute("candidatId", candidatId);
        model.addAttribute("evaluateurId", evaluateurId);
        model.addAttribute("statut", statut);
        return "recruteur/entretiens";
    }



    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        Interview entretien = interviewService.getInterviewById(id, appartenance.getOrganisation().getId());

        InterviewRequest modification = new InterviewRequest();
        modification.setEvaluateurId(entretien.getEvaluateur().getId());
        modification.setDate(entretien.getScheduledStart());
        modification.setHoraireInterview(entretien.getHoraireInterview());
        modification.setHoraireFin(entretien.getHoraireFin());
        modification.setLocalisation(entretien.getLocalisation());
        modification.setNotes(entretien.getNotes());

        model.addAttribute("entretien", entretien);
        model.addAttribute("modification", modification);
        model.addAttribute("evaluateurs", interviewService.getEvaluateurs(appartenance.getOrganisation()));
        model.addAttribute("peutModifier", entretien.getStatut() == InterviewStatut.SCHEDULED);
        model.addAttribute("retour", "/recruteur/entretiens");
        return "detail/entretien";
    }



    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @ModelAttribute("modification") InterviewRequest request,
                           RedirectAttributes redirect) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        Long organisationId = appartenance.getOrganisation().getId();
        Interview actuel = interviewService.getInterviewById(id, organisationId);

        Utilisateur evaluateur = new Utilisateur();
        evaluateur.setId(request.getEvaluateurId());

        Interview nouveau = new Interview();
        nouveau.setWorkflowStage(actuel.getWorkflowStage());
        nouveau.setEvaluateur(evaluateur);
        nouveau.setRecruteur(appartenance.getUtilisateur());
        nouveau.setScheduledStart(request.getDate());
        nouveau.setHoraireInterview(request.getHoraireInterview());
        nouveau.setHoraireFin(request.getHoraireFin());
        nouveau.setLocalisation(request.getLocalisation());
        nouveau.setNotes(request.getNotes());

        try {
            interviewService.modifierInterview(id, organisationId, nouveau);
            redirect.addFlashAttribute("message", "Entretien modifie.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/entretiens/" + id;
    }



    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes redirect) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        try {
            interviewService.annulerInterview(id, organisationId);
            redirect.addFlashAttribute("message", "Entretien annule.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/entretiens/" + id;
    }
}
