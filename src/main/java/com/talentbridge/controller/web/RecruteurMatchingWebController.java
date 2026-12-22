package com.talentbridge.controller.web;

import com.talentbridge.dto.MatchingCriteriaRequest;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.JobOffer;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.service.ApplicationService;
import com.talentbridge.service.JobOfferService;
import com.talentbridge.service.MatchingService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

import static com.talentbridge.enums.RoleType.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/matching")
public class RecruteurMatchingWebController {

    private final MatchingService matchingService;
    private final ApplicationService applicationService;
    private final JobOfferService jobOfferService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String page(@RequestParam(required = false) Long offerVersionId, Model model) {
        Long organisationId = organisation();

        if (offerVersionId != null) {
            model.addAttribute("resultats", matchingService.getResultsByOfferVersion(offerVersionId, organisationId));
        }

        List<JobOfferVersion> versions = new ArrayList<>();
        for (JobOffer offre : jobOfferService.getAllOffers(organisationId)) {
            versions.addAll(jobOfferService.getOfferVersions(offre.getId(), organisationId));
        }

        model.addAttribute("offerVersionId", offerVersionId);
        model.addAttribute("versions", versions);
        model.addAttribute("candidatures", applicationService.getAllApplications(organisationId));
        model.addAttribute("criteres", matchingService.getAllCriteriaVersions(organisationId));
        model.addAttribute("critere", new MatchingCriteriaRequest());
        return "recruteur/matching";
    }



    @PostMapping("/criteres")
    public String creerCritere(@ModelAttribute("critere") MatchingCriteriaRequest critere, RedirectAttributes redirect) {
        try {
            matchingService.createCriteria(critere, organisation());
            redirect.addFlashAttribute("message", "Critere cree.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/matching";
    }



    @PostMapping("/calculer")
    public String calculer(@RequestParam Long applicationId, @RequestParam(required = false) Long criteriaVersionId,
                           RedirectAttributes redirect) {
        Long organisationId = organisation();
        Application candidature = applicationService.getApplicationById(applicationId, organisationId);

        try {
            matchingService.calculate(candidature.getCandidat().getId(), candidature.getOffreVersion().getId(),
                    criteriaVersionId, organisationId);
            redirect.addFlashAttribute("message", "Score calcule.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/matching?offerVersionId=" + candidature.getOffreVersion().getId();
    }



    private Long organisation() {
        return utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
    }
}
