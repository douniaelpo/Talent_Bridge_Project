package com.talentbridge.controller.web;

import com.talentbridge.service.InterviewService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static com.talentbridge.enums.RoleType.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/entretiens")
public class RecruteurEntretienWebController {

    private final InterviewService interviewService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String liste(Model model) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        model.addAttribute("entretiens", interviewService.getAllInterviews(organisationId));
        return "recruteur/entretiens";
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
        return "redirect:/recruteur/entretiens";
    }



    @PostMapping("/{id}/terminer")
    public String terminer(@PathVariable Long id, RedirectAttributes redirect) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();

        try {
            interviewService.terminerInterview(id, organisationId);
            redirect.addFlashAttribute("message", "Entretien marque comme termine.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/entretiens";
    }
}
