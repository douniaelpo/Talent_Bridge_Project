package com.talentbridge.controller.web;

import com.talentbridge.enums.RoleType;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.service.ApplicationService;
import com.talentbridge.service.JobOfferService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/offres")
public class OffreWebController {

    private final JobOfferService jobOfferService;
    private final ApplicationService applicationService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String motCle, Model model) {
        model.addAttribute("offres", jobOfferService.searchOffers(motCle));
        model.addAttribute("motCle", motCle);
        return "offres/liste";
    }



    @GetMapping("/{versionId}")
    public String detail(@PathVariable Long versionId, Model model) {
        JobOfferVersion offre = null;

        for (JobOfferVersion version : jobOfferService.searchOffers("")) {
            if (version.getId().equals(versionId)) {
                offre = version;
            }
        }

        if (offre == null) {
            throw new ResourceNotFoundException("Offre introuvable");
        }

        model.addAttribute("offre", offre);
        return "offres/detail";
    }



    @PostMapping("/{versionId}/postuler")
    public String postuler(@PathVariable Long versionId, @RequestParam(required = false) String source,
                           RedirectAttributes redirect) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RoleType.CANDIDATE);

        try {
            applicationService.createApplication(appartenance.getUtilisateur(), versionId, source);
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/offres/" + versionId;
        }

        redirect.addFlashAttribute("message", "Votre candidature a bien ete envoyee.");
        return "redirect:/candidat/candidatures";
    }
}
