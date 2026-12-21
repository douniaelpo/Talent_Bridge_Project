package com.talentbridge.controller.web;

import com.talentbridge.dto.MembreRequest;
import com.talentbridge.dto.OrganisationRequest;
import com.talentbridge.entity.Organisation;
import com.talentbridge.enums.RoleType;
import com.talentbridge.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/organisations")
public class AdminWebController {

    private final AdminService adminService;



    @GetMapping
    public String liste(Model model) {
        model.addAttribute("organisations", adminService.getOrganisations());
        model.addAttribute("organisation", new OrganisationRequest());
        return "admin/organisations";
    }



    @PostMapping
    public String creer(@ModelAttribute("organisation") OrganisationRequest organisation, RedirectAttributes redirect) {
        try {
            adminService.creerOrganisation(organisation);
            redirect.addFlashAttribute("message", "Organisation creee.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/organisations";
    }



    @PostMapping("/{id}/etat")
    public String changerEtat(@PathVariable Long id) {
        adminService.changerEtatOrganisation(id);
        return "redirect:/admin/organisations";
    }



    @GetMapping("/{id}")
    public String membres(@PathVariable Long id, Model model) {
        Organisation organisation = adminService.getOrganisation(id);
        model.addAttribute("organisation", organisation);
        model.addAttribute("membres", adminService.getMembres(organisation));
        model.addAttribute("membre", new MembreRequest());
        model.addAttribute("roles", new RoleType[]{RoleType.COMPANY_MANAGER, RoleType.RECRUITER, RoleType.EVALUATOR});
        model.addAttribute("base", "/admin/organisations/" + id);
        return "admin/membres";
    }



    @PostMapping("/{id}/membres")
    public String ajouterMembre(@PathVariable Long id, @ModelAttribute("membre") MembreRequest membre, RedirectAttributes redirect) {
        try {
            adminService.ajouterMembre(adminService.getOrganisation(id), membre);
            redirect.addFlashAttribute("message", "Membre ajoute.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/organisations/" + id;
    }



    @PostMapping("/{id}/membres/{appartenanceId}/etat")
    public String changerEtatMembre(@PathVariable Long id, @PathVariable Long appartenanceId) {
        adminService.changerEtatMembre(appartenanceId, adminService.getOrganisation(id));
        return "redirect:/admin/organisations/" + id;
    }
}
