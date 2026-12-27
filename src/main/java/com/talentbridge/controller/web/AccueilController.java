package com.talentbridge.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {

    @GetMapping("/")
    public String index() {
        return "redirect:/offres";
    }



    @GetMapping("/accueil")
    public String accueil(Model model) {
        String role = (String) model.getAttribute("roleConnecte");

        if ("CANDIDATE".equals(role)) {
            return "redirect:/candidat/candidatures";
        }
        if ("PLATFORM_ADMIN".equals(role)) {
            return "redirect:/admin/organisations";
        }
        if ("EVALUATOR".equals(role)) {
            return "redirect:/evaluateur/entretiens";
        }
        if (role == null) {
            return "redirect:/login";
        }
        return "redirect:/recruteur/tableau-de-bord";
    }



    @GetMapping("/erreur")
    public String erreur() {
        return "erreur";
    }
}
