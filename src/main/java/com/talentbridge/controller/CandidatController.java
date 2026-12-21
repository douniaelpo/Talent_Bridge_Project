package com.talentbridge.controller;

import com.talentbridge.dto.*;
import com.talentbridge.entity.*;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static com.talentbridge.enums.RoleType.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/talentbridge/candidats/moi")
public class CandidatController {

    private final UtilisateurConnecte utilisateurConnecte;
    private final CandidateService candidateService;
    private final ExperienceService experienceService;
    private final EducationService educationService;
    private final LangueCandidatService langueService;
    private final CompetenceCandidatService competenceService;
    private final DocumentCVService cvService;
    private final SkillService skillService;




    @GetMapping
    public CandidateProfile getProfil() {
        return monProfil();
    }



    @PutMapping
    public CandidateProfile enregistrerProfil(@RequestBody ProfilRequest request) {
        Utilisateur utilisateur = utilisateurConnecte.getAppartenance(CANDIDATE).getUtilisateur();

        CandidateProfile profil = candidateService.findByUtilisateur(utilisateur).orElse(new CandidateProfile());
        profil.setUtilisateur(utilisateur);
        profil.setTelephone(request.getTelephone());
        profil.setLocalisation(request.getLocalisation());
        profil.setTitreProfessionnel(request.getTitreProfessionnel());
        profil.setResume(request.getResume());

        return candidateService.save(profil);
    }




    @GetMapping("/experiences")
    public List<Experience> getExperiences() {
        return experienceService.findByCandidateProfile(monProfil());
    }



    @PostMapping("/experiences")
    public Experience ajouterExperience(@RequestBody ExperienceRequest request) {
        Experience experience = new Experience();
        experience.setCandidateProfile(monProfil());
        experience.setEntreprise(request.getEntreprise());
        experience.setPoste(request.getPoste());
        experience.setDescription(request.getDescription());
        experience.setDatedebut(request.getDateDebut());
        experience.setDatefin(request.getDateFin());
        experience.setCurrentPosition(request.isPosteActuel());

        return experienceService.save(experience);
    }



    @DeleteMapping("/experiences/{id}")
    public void supprimerExperience(@PathVariable Long id) {
        verifierProprietaire(experienceService.findById(id).getCandidateProfile());
        experienceService.delete(id);
    }




    @GetMapping("/formations")
    public List<Education> getFormations() {
        return educationService.findByCandidateProfile(monProfil());
    }



    @PostMapping("/formations")
    public Education ajouterFormation(@RequestBody EducationRequest request) {
        Education formation = new Education();
        formation.setCandidateProfile(monProfil());
        formation.setEtablissement(request.getEtablissement());
        formation.setDiplome(request.getDiplome());
        formation.setDomaineEtudes(request.getDomaineEtudes());
        formation.setDateDebut(request.getDateDebut());
        formation.setDateFin(request.getDateFin());
        formation.setDescription(request.getDescription());

        return educationService.save(formation);
    }



    @DeleteMapping("/formations/{id}")
    public void supprimerFormation(@PathVariable Long id) {
        verifierProprietaire(educationService.findById(id).getCandidateProfile());
        educationService.delete(id);
    }




    @GetMapping("/langues")
    public List<CandidateLanguage> getLangues() {
        return langueService.findByCandidateProfile(monProfil());
    }



    @PostMapping("/langues")
    public CandidateLanguage ajouterLangue(@RequestBody LangueRequest request) {
        CandidateLanguage langue = new CandidateLanguage();
        langue.setCandidateProfile(monProfil());
        langue.setLangue(request.getLangue());
        langue.setNiveau(request.getNiveau());

        return langueService.save(langue);
    }



    @DeleteMapping("/langues/{id}")
    public void supprimerLangue(@PathVariable Long id) {
        verifierProprietaire(langueService.findById(id).getCandidateProfile());
        langueService.delete(id);
    }




    @GetMapping("/competences")
    public List<CandidateCompetences> getCompetences() {
        return competenceService.findByCandidateProfile(monProfil());
    }



    @PostMapping("/competences")
    public CandidateCompetences ajouterCompetence(@RequestBody CompetenceRequest request) {
        CandidateCompetences competence = new CandidateCompetences();
        competence.setCandidateProfile(monProfil());
        competence.setCompetence(skillService.getSkillById(request.getSkillId()));
        competence.setNiveau(request.getNiveau());
        competence.setAnneeExperience(request.getAnneeExperience());

        return competenceService.save(competence);
    }



    @DeleteMapping("/competences/{id}")
    public void supprimerCompetence(@PathVariable Long id) {
        verifierProprietaire(competenceService.findById(id).getCandidateProfile());
        competenceService.delete(id);
    }




    @GetMapping("/cvs")
    public List<CvDocument> getCvs() {
        return cvService.findByCandidateProfile(monProfil());
    }



    @PostMapping("/cvs")
    public CvDocument ajouterCv(@RequestParam("fichier") MultipartFile fichier) throws IOException {
        CvDocument cv = new CvDocument();
        cv.setCandidateProfile(monProfil());
        cv.setFileName(fichier.getOriginalFilename());
        cv.setContentType(fichier.getContentType());
        cv.setFileContent(fichier.getBytes());
        cv.setUploadedAt(LocalDateTime.now());

        return cvService.save(cv);
    }



    @GetMapping("/cvs/{id}")
    public ResponseEntity<byte[]> telechargerCv(@PathVariable Long id) {
        CvDocument cv = cvService.findById(id);
        verifierProprietaire(cv.getCandidateProfile());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + cv.getFileName() + "\"")
                .header(HttpHeaders.CONTENT_TYPE, cv.getContentType())
                .body(cv.getFileContent());
    }



    @DeleteMapping("/cvs/{id}")
    public void supprimerCv(@PathVariable Long id) {
        verifierProprietaire(cvService.findById(id).getCandidateProfile());
        cvService.delete(id);
    }




    private CandidateProfile monProfil() {
        Utilisateur utilisateur = utilisateurConnecte.getAppartenance(CANDIDATE).getUtilisateur();
        return candidateService.findByUtilisateur(utilisateur)
                .orElseThrow(() -> new ResourceNotFoundException("Remplissez d'abord votre profil"));
    }



    private void verifierProprietaire(CandidateProfile profil) {
        if (!profil.getId().equals(monProfil().getId())) {
            throw new ResourceNotFoundException("Element introuvable");
        }
    }
}
