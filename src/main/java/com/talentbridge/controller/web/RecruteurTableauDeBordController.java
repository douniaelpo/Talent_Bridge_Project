package com.talentbridge.controller.web;

import com.talentbridge.service.ApplicationService;
import com.talentbridge.service.RecruitmentStatistiquesService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import static com.talentbridge.service.UtilisateurConnecte.*;

@Controller
@RequiredArgsConstructor
public class RecruteurTableauDeBordController {

    private final RecruitmentStatistiquesService statistiquesService;
    private final ApplicationService applicationService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping("/recruteur/tableau-de-bord")
    public String tableauDeBord(Model model) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUTEUR, MANAGER, ADMIN).getOrganisation().getId();

        model.addAttribute("stats", statistiquesService.getStatistiques(organisationId));
        model.addAttribute("candidatures", applicationService.getAllApplications(organisationId));
        return "recruteur/tableau-de-bord";
    }
}
