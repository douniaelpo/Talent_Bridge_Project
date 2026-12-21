package com.talentbridge.controller.web;

import com.talentbridge.dto.MatchingCriteriaRequest;
import com.talentbridge.entity.MatchingCriteriaVersion;
import com.talentbridge.service.ApplicationService;
import com.talentbridge.service.MatchingService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static com.talentbridge.enums.RoleType.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/matching")
public class RecruteurMatchingWebController {

    private final MatchingService matchingService;
    private final ApplicationService applicationService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String page(@RequestParam(required = false) Long offerVersionId, Model model) {
        Long organisationId = organisation();

        if (offerVersionId != null) {
            model.addAttribute("resultats", matchingService.getResultsByOfferVersion(offerVersionId, organisationId));
        }

        model.addAttribute("offerVersionId", offerVersionId);
        model.addAttribute("candidatures", applicationService.getAllApplications(organisationId));
        model.addAttribute("critere", new MatchingCriteriaRequest());
        return "recruteur/matching";
    }



    @PostMapping("/criteres")
    public String creerCritere(@ModelAttribute("critere") MatchingCriteriaRequest critere, RedirectAttributes redirect) {
        try {
            MatchingCriteriaVersion version = matchingService.createCriteria(critere, organisation());
            redirect.addFlashAttribute("message", "Critere cree. Id de la version a utiliser : " + version.getId());
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/matching";
    }



    @PostMapping("/calculer")
    public String calculer(@RequestParam Long candidateId, @RequestParam Long offerVersionId,
                           @RequestParam(required = false) Long criteriaVersionId, RedirectAttributes redirect) {
        try {
            matchingService.calculate(candidateId, offerVersionId, criteriaVersionId, organisation());
            redirect.addFlashAttribute("message", "Score calcule.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/matching?offerVersionId=" + offerVersionId;
    }



    private Long organisation() {
        return utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
    }
}
