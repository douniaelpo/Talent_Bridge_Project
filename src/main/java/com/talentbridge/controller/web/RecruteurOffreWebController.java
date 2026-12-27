package com.talentbridge.controller.web;

import com.talentbridge.dto.JobOfferRequest;
import com.talentbridge.dto.RequiredCompetencyRequest;
import com.talentbridge.dto.MatchingResultResponse;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.JobOffer;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.enums.ContractType;
import com.talentbridge.enums.ProficiencyLevel;
import com.talentbridge.service.ApplicationService;
import com.talentbridge.service.JobOfferService;
import com.talentbridge.service.MatchingService;
import com.talentbridge.service.RequiredCompetencyService;
import com.talentbridge.service.SkillService;
import com.talentbridge.service.UtilisateurConnecte;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.talentbridge.enums.RoleType.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/offres")
public class RecruteurOffreWebController {

    private final JobOfferService jobOfferService;
    private final RequiredCompetencyService competencyService;
    private final SkillService skillService;
    private final UtilisateurConnecte utilisateurConnecte;
    private final MatchingService matchingService;
    private final ApplicationService applicationService;



    @GetMapping
    public String liste(Model model) {
        Long organisationId = organisation();
        List<JobOffer> offres = jobOfferService.getAllOffers(organisationId);

        Map<Long, JobOfferVersion> courantes = new HashMap<>();
        for (JobOffer offre : offres) {
            courantes.put(offre.getId(), versionCourante(offre, organisationId));
        }

        model.addAttribute("offres", offres);
        model.addAttribute("courantes", courantes);
        return "recruteur/offres";
    }



    @GetMapping("/nouvelle")
    public String nouvelle(Model model) {
        model.addAttribute("offre", new JobOfferRequest());
        model.addAttribute("contrats", ContractType.values());
        model.addAttribute("criteres", matchingService.getAllCriteriaVersions(organisation()));
        return "recruteur/offre-form";
    }



    @PostMapping("/nouvelle")
    public String creer(@Valid @ModelAttribute("offre") JobOfferRequest offre, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("contrats", ContractType.values());
            model.addAttribute("criteres", matchingService.getAllCriteriaVersions(organisation()));
            return "recruteur/offre-form";
        }

        JobOffer creee = jobOfferService.createOffer(offre, organisation());
        return "redirect:/recruteur/offres/" + creee.getId();
    }



    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Long organisationId = organisation();
        JobOffer offre = jobOfferService.getOfferById(id, organisationId);
        JobOfferVersion courante = versionCourante(offre, organisationId);

        JobOfferRequest nouvelleVersion = new JobOfferRequest();
        nouvelleVersion.setTitle(courante.getTitle());
        nouvelleVersion.setDescription(courante.getDescription());
        nouvelleVersion.setMissions(courante.getMissions());
        nouvelleVersion.setMinExperienceYears(courante.getMinExperienceYears());
        nouvelleVersion.setLocation(courante.getLocation());
        nouvelleVersion.setContractType(courante.getContractType());

        model.addAttribute("offre", offre);
        model.addAttribute("courante", courante);
        model.addAttribute("versions", jobOfferService.getOfferVersions(id, organisationId));
        model.addAttribute("competences", competencyService.getCompetencies(courante.getId(), organisationId));
        model.addAttribute("skills", skillService.getAllSkills());
        model.addAttribute("niveaux", ProficiencyLevel.values());
        model.addAttribute("contrats", ContractType.values());
        model.addAttribute("competence", new RequiredCompetencyRequest());
        model.addAttribute("nouvelleVersion", nouvelleVersion);
        model.addAttribute("criteres", matchingService.getAllCriteriaVersions(organisationId));

        List<Application> candidatures = new ArrayList<>();
        Map<Long, Double> scores = new HashMap<>();

        for (Application a : applicationService.getAllApplications(organisationId)) {
            if (a.getOffreVersion().getOffer().getId().equals(id)) {
                candidatures.add(a);
                MatchingResultResponse r = matchingService.getDernierResultat(a.getCandidat().getId(), a.getOffreVersion().getId(), organisationId);
                if (r != null) {
                    scores.put(a.getId(), r.getTotalScore());
                }
            }
        }

        candidatures.sort((a, b) -> Double.compare(scores.getOrDefault(b.getId(), -1.0), scores.getOrDefault(a.getId(), -1.0)));

        model.addAttribute("candidatures", candidatures);
        model.addAttribute("scores", scores);
        return "recruteur/offre-detail";
    }



    @PostMapping("/{id}/publier")
    public String publier(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            jobOfferService.publishOffer(id, organisation());
            redirect.addFlashAttribute("message", "Offre publiee.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/offres/" + id;
    }



    @PostMapping("/{id}/depublier")
    public String depublier(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            jobOfferService.unpublishOffer(id, organisation());
            redirect.addFlashAttribute("message", "Offre depubliee : les candidats ne la voient plus.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/offres/" + id;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            jobOfferService.deleteOffer(id, organisation());
            redirect.addFlashAttribute("message", "Offre supprimee.");
            return "redirect:/recruteur/offres";
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/recruteur/offres/" + id;
        }
    }

    @PostMapping("/{id}/versions")
    public String nouvelleVersion(@PathVariable Long id, @Valid @ModelAttribute("nouvelleVersion") JobOfferRequest request,
                                  BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("erreur", "Le titre, le lieu et le contrat sont obligatoires.");
            return "redirect:/recruteur/offres/" + id;
        }

        try {
            jobOfferService.createNewVersion(id, request, organisation());
            redirect.addFlashAttribute("message", "Nouvelle version creee.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/offres/" + id;
    }



    @PostMapping("/{id}/competences")
    public String ajouterCompetence(@PathVariable Long id, @RequestParam Long versionId,
                                    @ModelAttribute("competence") RequiredCompetencyRequest competence,
                                    RedirectAttributes redirect) {
        try {
            competencyService.addCompetency(versionId, competence, organisation());
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/offres/" + id;
    }



    @PostMapping("/{id}/competences/{competenceId}/supprimer")
    public String supprimerCompetence(@PathVariable Long id, @PathVariable Long competenceId,
                                      @RequestParam Long versionId, RedirectAttributes redirect) {
        try {
            competencyService.removeCompetency(versionId, competenceId, organisation());
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/offres/" + id;
    }



    private Long organisation() {
        return utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
    }

    private JobOfferVersion versionCourante(JobOffer offre, Long organisationId) {
        for (JobOfferVersion version : jobOfferService.getOfferVersions(offre.getId(), organisationId)) {
            if (version.getVersionNumber().equals(offre.getCurrentVersionNumber())) {
                return version;
            }
        }
        return null;
    }
}
