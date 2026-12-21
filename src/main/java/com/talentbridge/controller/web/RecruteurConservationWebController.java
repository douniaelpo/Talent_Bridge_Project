package com.talentbridge.controller.web;

import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.PolitiqueConservation;
import com.talentbridge.enums.RoleType;
import com.talentbridge.service.ConservationService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/conservation")
public class RecruteurConservationWebController {

    private final ConservationService conservationService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String page(Model model) {
        model.addAttribute("politique", conservationService.getPolitique(monOrganisation().getId()));
        return "recruteur/conservation";
    }



    @PostMapping
    public String enregistrer(@RequestParam Integer mois, RedirectAttributes redirect) {
        try {
            conservationService.enregistrerPolitique(monOrganisation(), mois);
            redirect.addFlashAttribute("message", "Politique enregistree.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/conservation";
    }



    @PostMapping("/lancer")
    public String lancer(RedirectAttributes redirect) {
        PolitiqueConservation politique = conservationService.getPolitique(monOrganisation().getId());

        if (politique == null) {
            redirect.addFlashAttribute("erreur", "Definissez d'abord une duree de conservation.");
        } else {
            int nombre = conservationService.anonymiser(politique);
            redirect.addFlashAttribute("message", nombre + " candidature(s) anonymisee(s).");
        }
        return "redirect:/recruteur/conservation";
    }



    private Organisation monOrganisation() {
        return utilisateurConnecte.getAppartenance(RoleType.COMPANY_MANAGER).getOrganisation();
    }
}
