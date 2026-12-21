package com.talentbridge.controller.web;

import com.talentbridge.dto.MembreRequest;
import com.talentbridge.entity.Organisation;
import com.talentbridge.enums.RoleType;
import com.talentbridge.service.AdminService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/equipe")
public class RecruteurEquipeWebController {

    private final AdminService adminService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String membres(Model model) {
        Organisation organisation = monOrganisation();
        model.addAttribute("organisation", organisation);
        model.addAttribute("membres", adminService.getMembres(organisation));
        model.addAttribute("membre", new MembreRequest());
        model.addAttribute("roles", new RoleType[]{RoleType.RECRUITER, RoleType.EVALUATOR});
        model.addAttribute("base", "/recruteur/equipe");
        return "admin/membres";
    }



    @PostMapping("/membres")
    public String ajouterMembre(@ModelAttribute("membre") MembreRequest membre, RedirectAttributes redirect) {
        try {
            if (membre.getRole() != RoleType.RECRUITER && membre.getRole() != RoleType.EVALUATOR) {
                throw new IllegalArgumentException("Vous pouvez ajouter seulement des recruteurs et des evaluateurs");
            }
            adminService.ajouterMembre(monOrganisation(), membre);
            redirect.addFlashAttribute("message", "Membre ajoute.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/equipe";
    }



    @PostMapping("/membres/{appartenanceId}/etat")
    public String changerEtatMembre(@PathVariable Long appartenanceId) {
        adminService.changerEtatMembre(appartenanceId, monOrganisation());
        return "redirect:/recruteur/equipe";
    }



    private Organisation monOrganisation() {
        return utilisateurConnecte.getAppartenance(RoleType.COMPANY_MANAGER).getOrganisation();
    }
}
