package com.talentbridge.controller.web;

import com.talentbridge.dto.InterviewRequest;
import com.talentbridge.entity.*;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.enums.DecisionType;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.talentbridge.enums.RoleType.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/candidatures")
public class RecruteurCandidatureWebController {

    private final ApplicationService applicationService;
    private final ApplicationWorkflowProgressionService progressionService;
    private final ApplicationWorkflowHistoriqueService historiqueService;
    private final DecisionService decisionService;
    private final InterviewService interviewService;
    private final EvaluationService evaluationService;
    private final AvailabilityService availabilityService;
    private final MatchingService matchingService;
    private final JobOfferService jobOfferService;
    private final ExperienceService experienceService;
    private final EducationService educationService;
    private final LangueCandidatService langueService;
    private final CompetenceCandidatService competenceService;
    private final DocumentCVService cvService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String liste(@RequestParam(required = false) ApplicationStatut statut,
                        @RequestParam(required = false) Long offreId, Model model) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();

        List<Application> candidatures = new ArrayList<>();
        for (Application a : applicationService.getAllApplications(organisationId)) {
            if ((statut == null || a.getStatut() == statut)
                    && (offreId == null || a.getOffreVersion().getOffer().getId().equals(offreId))) {
                candidatures.add(a);
            }
        }

        Map<Long, Double> scoresTechniques = new HashMap<>();
        for (Evaluation ev : evaluationService.getAllEvaluations(organisationId)) {
            scoresTechniques.put(ev.getApplication().getId(), ev.getScoreTechnique());
        }

        model.addAttribute("candidatures", candidatures);
        model.addAttribute("scoresTechniques", scoresTechniques);
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", ApplicationStatut.values());
        model.addAttribute("offreId", offreId);
        Map<Long, String> offres = new LinkedHashMap<>();
        for (JobOffer offre : jobOfferService.getAllOffers(organisationId)) {
            offres.put(offre.getId(), jobOfferService.getOfferVersions(offre.getId(), organisationId).get(0).getTitle());
        }
        model.addAttribute("offres", offres);
        return "recruteur/candidatures";
    }



    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, @RequestParam(required = false) Long evaluateurId,
                         @RequestParam(defaultValue = "60") int duree,
                         @RequestParam(required = false) LocalDate date,
                         @RequestParam(required = false) LocalTime debut,
                         @RequestParam(required = false) LocalTime fin, Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        Long organisationId = appartenance.getOrganisation().getId();
        Application candidature = applicationService.getApplicationById(id, organisationId);
        CandidateProfile profil = candidature.getCandidat();

        InterviewRequest entretien = new InterviewRequest();
        entretien.setApplicationId(candidature.getId());
        entretien.setWorkflowStageId(candidature.getCurrentStage().getId());
        entretien.setEvaluateurId(evaluateurId);
        entretien.setDate(date);
        entretien.setHoraireInterview(debut);
        entretien.setHoraireFin(fin);

        List<Interview> entretiens = interviewService.getInterviewsByApplicationId(id, organisationId);
        List<Evaluation> evaluations = evaluationService.getEvaluationsByApplicationId(id, organisationId);

        model.addAttribute("candidature", candidature);
        model.addAttribute("experiences", experienceService.findByCandidateProfile(profil));
        model.addAttribute("formations", educationService.findByCandidateProfile(profil));
        model.addAttribute("langues", langueService.findByCandidateProfile(profil));
        model.addAttribute("competences", competenceService.findByCandidateProfile(profil));
        model.addAttribute("cvs", cvService.findByCandidateProfile(profil));
        model.addAttribute("historique", historiqueService.getHistoriqueByApplicationId(id, organisationId));
        model.addAttribute("entretiens", entretiens);
        model.addAttribute("evaluations", evaluations);
        model.addAttribute("dernierEntretien", dernierEntretienTermine(entretiens));
        model.addAttribute("derniereEvaluation", evaluations.isEmpty() ? null : evaluations.get(evaluations.size() - 1));
        model.addAttribute("score", matchingService.getDernierResultat(profil.getId(), candidature.getOffreVersion().getId(), organisationId));
        model.addAttribute("decision", decisionService.getDecision(id, organisationId));
        model.addAttribute("evaluateurs", interviewService.getEvaluateurs(appartenance.getOrganisation()));
        model.addAttribute("dispoCandidat", availabilityService.getDisponibilitesByOwner(
                profil.getUtilisateur().getId(), AvailabilityOwnerType.CANDIDAT));
        model.addAttribute("entretien", entretien);
        model.addAttribute("decisions", DecisionType.values());
        model.addAttribute("evaluateurChoisi", evaluateurId);
        model.addAttribute("duree", duree);

        if (evaluateurId != null && date == null) {
            try {
                model.addAttribute("creneaux", interviewService.trouverCreneaux(id, organisationId, evaluateurId, duree));
            } catch (RuntimeException e) {
                model.addAttribute("erreur", e.getMessage());
            }
        }
        return "recruteur/candidature-detail";
    }



    @PostMapping("/{id}/etape-suivante")
    public String etapeSuivante(@PathVariable Long id, @RequestParam String raison, RedirectAttributes redirect) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        try {
            progressionService.passerEtapeSuivante(id, appartenance.getOrganisation().getId(),
                    appartenance.getUtilisateur(), raison);
            redirect.addFlashAttribute("message", "La candidature est passee a l'etape suivante.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/candidatures/" + id;
    }



    @PostMapping("/{id}/decision")
    public String decision(@PathVariable Long id, @RequestParam DecisionType decisionType,
                           @RequestParam String raison, RedirectAttributes redirect) {
        try {
            Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
            decisionService.prendreDecision(id, appartenance.getOrganisation().getId(),
                    appartenance.getUtilisateur(), appartenance.getRole(), decisionType, raison);
            redirect.addFlashAttribute("message", "Decision enregistree.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/candidatures/" + id;
    }



    @PostMapping("/{id}/score")
    public String calculerScore(@PathVariable Long id, RedirectAttributes redirect) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        Application candidature = applicationService.getApplicationById(id, organisationId);
        try {
            matchingService.calculate(candidature.getCandidat().getId(), candidature.getOffreVersion().getId(), null, organisationId);
            redirect.addFlashAttribute("message", "Score de matching calcule.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/candidatures/" + id;
    }



    @GetMapping("/{id}/cv/{cvId}")
    public ResponseEntity<byte[]> telechargerCv(@PathVariable Long id, @PathVariable Long cvId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        Application candidature = applicationService.getApplicationById(id, organisationId);
        CvDocument cv = cvService.findById(cvId);

        if (candidature.isAnonymise() || !cv.getCandidateProfile().getId().equals(candidature.getCandidat().getId())) {
            throw new ResourceNotFoundException("CV introuvable");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + cv.getFileName() + "\"")
                .header(HttpHeaders.CONTENT_TYPE, cv.getContentType())
                .body(cv.getFileContent());
    }



    @PostMapping("/{id}/entretiens")
    public String programmerEntretien(@PathVariable Long id, @ModelAttribute("entretien") InterviewRequest request,
                                      RedirectAttributes redirect) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);

        Application application = new Application();
        application.setId(id);

        WorkflowStage stage = new WorkflowStage();
        stage.setId(request.getWorkflowStageId());

        Utilisateur evaluateur = new Utilisateur();
        evaluateur.setId(request.getEvaluateurId());

        Interview interview = new Interview();
        interview.setOrganisation(appartenance.getOrganisation());
        interview.setApplication(application);
        interview.setWorkflowStage(stage);
        interview.setEvaluateur(evaluateur);
        interview.setRecruteur(appartenance.getUtilisateur());
        interview.setScheduledStart(request.getDate());
        interview.setHoraireInterview(request.getHoraireInterview());
        interview.setHoraireFin(request.getHoraireFin());
        interview.setLocalisation(request.getLocalisation());
        interview.setNotes(request.getNotes());

        try {
            interviewService.programmerInterview(interview);
            redirect.addFlashAttribute("message", "Entretien programme.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/candidatures/" + id;
    }



    private Interview dernierEntretienTermine(List<Interview> entretiens) {
        Interview dernier = null;
        for (Interview i : entretiens) {
            if (i.getCompteRendu() != null) {
                dernier = i;
            }
        }
        return dernier;
    }
}
