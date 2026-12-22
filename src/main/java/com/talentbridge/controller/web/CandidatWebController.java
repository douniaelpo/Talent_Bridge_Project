package com.talentbridge.controller.web;

import com.talentbridge.enums.RoleType;
import com.talentbridge.entity.*;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/candidat")
public class CandidatWebController {

    private final UtilisateurConnecte utilisateurConnecte;
    private final CandidateService candidateService;
    private final ExperienceService experienceService;
    private final EducationService educationService;
    private final LangueCandidatService langueService;
    private final CompetenceCandidatService competenceService;
    private final DocumentCVService cvService;
    private final SkillService skillService;
    private final ApplicationService applicationService;
    private final InterviewService interviewService;



    @GetMapping("/profil")
    public String profil(Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RoleType.CANDIDATE);
        CandidateProfile profil = candidateService.findByUtilisateur(appartenance.getUtilisateur()).orElse(null);

        model.addAttribute("utilisateur", appartenance.getUtilisateur());
        model.addAttribute("profil", profil != null ? profil : new CandidateProfile());
        model.addAttribute("profilExiste", profil != null);

        if (profil != null) {
            model.addAttribute("experiences", experienceService.findByCandidateProfile(profil));
            model.addAttribute("formations", educationService.findByCandidateProfile(profil));
            model.addAttribute("langues", langueService.findByCandidateProfile(profil));
            model.addAttribute("competences", competenceService.findByCandidateProfile(profil));
            model.addAttribute("cvs", cvService.findByCandidateProfile(profil));
        }

        model.addAttribute("skills", skillService.getAllSkills());
        model.addAttribute("experience", new Experience());
        model.addAttribute("formation", new Education());
        model.addAttribute("langue", new CandidateLanguage());
        model.addAttribute("competence", new CandidateCompetences());
        return "candidat/profil";
    }



    @PostMapping("/profil")
    public String enregistrerProfil(@ModelAttribute("profil") CandidateProfile form, RedirectAttributes redirect) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RoleType.CANDIDATE);
        CandidateProfile profil = candidateService.findByUtilisateur(appartenance.getUtilisateur()).orElse(null);

        if (profil == null) {
            profil = new CandidateProfile();
            profil.setUtilisateur(appartenance.getUtilisateur());
        }

        profil.setTitreProfessionnel(form.getTitreProfessionnel());
        profil.setTelephone(form.getTelephone());
        profil.setLocalisation(form.getLocalisation());
        profil.setResume(form.getResume());
        candidateService.save(profil);

        redirect.addFlashAttribute("message", "Profil enregistre.");
        return "redirect:/candidat/profil";
    }



    @PostMapping("/experiences")
    public String ajouterExperience(@ModelAttribute("experience") Experience experience) {
        experience.setId(null);
        experience.setCandidateProfile(monProfil());
        experienceService.save(experience);
        return "redirect:/candidat/profil";
    }



    @PostMapping("/experiences/{id}/supprimer")
    public String supprimerExperience(@PathVariable Long id) {
        if (experienceService.findById(id).getCandidateProfile().getId().equals(monProfil().getId())) {
            experienceService.delete(id);
        }
        return "redirect:/candidat/profil";
    }



    @PostMapping("/formations")
    public String ajouterFormation(@ModelAttribute("formation") Education formation) {
        formation.setId(null);
        formation.setCandidateProfile(monProfil());
        educationService.save(formation);
        return "redirect:/candidat/profil";
    }



    @PostMapping("/formations/{id}/supprimer")
    public String supprimerFormation(@PathVariable Long id) {
        if (educationService.findById(id).getCandidateProfile().getId().equals(monProfil().getId())) {
            educationService.delete(id);
        }
        return "redirect:/candidat/profil";
    }



    @PostMapping("/langues")
    public String ajouterLangue(@ModelAttribute("langue") CandidateLanguage langue) {
        langue.setId(null);
        langue.setCandidateProfile(monProfil());
        langueService.save(langue);
        return "redirect:/candidat/profil";
    }



    @PostMapping("/langues/{id}/supprimer")
    public String supprimerLangue(@PathVariable Long id) {
        if (langueService.findById(id).getCandidateProfile().getId().equals(monProfil().getId())) {
            langueService.delete(id);
        }
        return "redirect:/candidat/profil";
    }



    @PostMapping("/competences")
    public String ajouterCompetence(@ModelAttribute("competence") CandidateCompetences competence,
                                    @RequestParam Long skillId) {
        competence.setId(null);
        competence.setCompetence(skillService.getSkillById(skillId));
        competence.setCandidateProfile(monProfil());
        competenceService.save(competence);
        return "redirect:/candidat/profil";
    }



    @PostMapping("/competences/{id}/supprimer")
    public String supprimerCompetence(@PathVariable Long id) {
        if (competenceService.findById(id).getCandidateProfile().getId().equals(monProfil().getId())) {
            competenceService.delete(id);
        }
        return "redirect:/candidat/profil";
    }



    @PostMapping("/cv")
    public String ajouterCv(@RequestParam("fichier") MultipartFile fichier, RedirectAttributes redirect) throws IOException {
        if (fichier.isEmpty()) {
            redirect.addFlashAttribute("erreur", "Choisissez un fichier.");
            return "redirect:/candidat/profil";
        }

        CvDocument cv = new CvDocument();
        cv.setCandidateProfile(monProfil());
        cv.setFileName(fichier.getOriginalFilename());
        cv.setContentType(fichier.getContentType());
        cv.setFileContent(fichier.getBytes());
        cv.setUploadedAt(LocalDateTime.now());
        cvService.save(cv);

        redirect.addFlashAttribute("message", "CV ajoute.");
        return "redirect:/candidat/profil";
    }



    @GetMapping("/cv/{id}")
    public ResponseEntity<byte[]> telechargerCv(@PathVariable Long id) {
        CvDocument cv = cvService.findById(id);

        if (!cv.getCandidateProfile().getId().equals(monProfil().getId())) {
            throw new ResourceNotFoundException("CV introuvable");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + cv.getFileName() + "\"")
                .header(HttpHeaders.CONTENT_TYPE, cv.getContentType())
                .body(cv.getFileContent());
    }



    @GetMapping("/candidatures")
    public String mesCandidatures(Model model) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RoleType.CANDIDATE);
        List<Application> candidatures = applicationService.getMesCandidatures(appartenance.getUtilisateur());

        Map<Long, List<Interview>> entretiens = new HashMap<>();
        for (Application c : candidatures) {
            entretiens.put(c.getId(), interviewService.getInterviewsByApplicationId(c.getId(), c.getOrganisation().getId()));
        }

        model.addAttribute("candidatures", candidatures);
        model.addAttribute("entretiens", entretiens);
        return "candidat/candidatures";
    }



    private CandidateProfile monProfil() {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RoleType.CANDIDATE);
        return candidateService.findByUtilisateur(appartenance.getUtilisateur())
                .orElseThrow(() -> new ResourceNotFoundException("Remplissez d'abord votre profil"));
    }
}
