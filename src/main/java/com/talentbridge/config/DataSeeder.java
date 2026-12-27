package com.talentbridge.config;

import com.talentbridge.entity.*;
import com.talentbridge.dto.JobOfferRequest;
import com.talentbridge.dto.MatchingCriteriaRequest;
import com.talentbridge.dto.RequiredCompetencyRequest;
import com.talentbridge.enums.ContractType;
import com.talentbridge.enums.ProficiencyLevel;
import com.talentbridge.enums.RoleType;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.enums.SkillType;
import com.talentbridge.repository.*;
import com.talentbridge.service.JobOfferService;
import com.talentbridge.service.MatchingService;
import com.talentbridge.service.OrganisationWorkflowService;
import com.talentbridge.service.RequiredCompetencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final SkillCategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final OrganisationRepository organisationRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final AppartenanceRepository appartenanceRepo;
    private final CandidateProfileRepository candidateProfileRepo;
    private final CandidateCompetencesRepository candidateCompetencesRepo;
    private final PasswordEncoder passwordEncoder;
    private final OrganisationWorkflowService workflowService;
    private final MatchingService matchingService;
    private final JobOfferService jobOfferService;
    private final RequiredCompetencyService competencyService;




    @Override
    public void run(String... args) {

        if (categoryRepository.count() == 0) {
            ajouterCompetences();
        }

        if (utilisateurRepo.count() == 0) {
            ajouterComptes();
        }
    }




    private void ajouterCompetences() {

        SkillCategory languages = category("Programming Languages", "Programming language competencies");
        SkillCategory tools = category("Frameworks and Tools", "Frameworks, libraries and tools");
        SkillCategory soft = category("Soft Skills", "Functional and behavioural competencies");
        SkillCategory spoken = category("Spoken Languages", "Language competencies");

        skill("Java", SkillType.TECHNICAL, languages);
        skill("Python", SkillType.TECHNICAL, languages);
        skill("JavaScript", SkillType.TECHNICAL, languages);
        skill("SQL", SkillType.TECHNICAL, languages);
        skill("Spring Boot", SkillType.TECHNICAL, tools);
        skill("React", SkillType.TECHNICAL, tools);
        skill("Git", SkillType.TECHNICAL, tools);
        skill("Docker", SkillType.TECHNICAL, tools);
        skill("Project Management", SkillType.FUNCTIONAL, soft);
        skill("Communication", SkillType.FUNCTIONAL, soft);
        skill("Teamwork", SkillType.FUNCTIONAL, soft);
        skill("English", SkillType.LANGUAGE, spoken);
        skill("French", SkillType.LANGUAGE, spoken);
        skill("Arabic", SkillType.LANGUAGE, spoken);
    }




    private void ajouterComptes() {

        Organisation atlas = new Organisation();
        atlas.setNomEntreprise("Atlas Digital");
        atlas.setCode("ATLAS");
        atlas = organisationRepo.save(atlas);

        utilisateur("manager@atlas.ma", "Karim", "Bennani", atlas, RoleType.COMPANY_MANAGER);
        utilisateur("recruteur@atlas.ma", "Salma", "Idrissi", atlas, RoleType.RECRUITER);
        utilisateur("evaluateur@atlas.ma", "Omar", "Tazi", atlas, RoleType.EVALUATOR);
        Utilisateur yassine = utilisateur("candidat@atlas.ma", "Yassine", "Alami", null, RoleType.CANDIDATE);
        utilisateur("admin@talentbridge.ma", "Admin", "Plateforme", null, RoleType.PLATFORM_ADMIN);

        CandidateProfile profil = new CandidateProfile();
        profil.setUtilisateur(yassine);
        profil.setTitreProfessionnel("Developpeur Java junior");
        profil.setLocalisation("Rabat");
        profil = candidateProfileRepo.save(profil);

        Skill java = skillRepository.findByNameIgnoreCase("Java").orElseThrow();
        Skill spring = skillRepository.findByNameIgnoreCase("Spring Boot").orElseThrow();

        CandidateCompetences competence = new CandidateCompetences();
        competence.setCandidateProfile(profil);
        competence.setCompetence(java);
        competence.setNiveau(ProficiencyLevel.ADVANCED);
        competence.setAnneeExperience(2);
        candidateCompetencesRepo.save(competence);

        ajouterProcessusEtOffre(atlas.getId(), java, spring);
    }




    private void ajouterProcessusEtOffre(Long organisationId, Skill java, Skill spring) {

        OrganisationWorkflow workflow = workflowService.creerWorkflow(organisationId, "Processus standard", "Processus de demo");
        workflowService.ajouterEtape(organisationId, workflow.getId(), "Examen du dossier", WorkflowStageType.EXAMEN_CANDIDATURE, 1);
        workflowService.ajouterEtape(organisationId, workflow.getId(), "Entretien", WorkflowStageType.ENTRETIEN, 2);
        workflowService.ajouterEtape(organisationId, workflow.getId(), "Evaluation technique", WorkflowStageType.EVALUATION_TECHNIQUE, 3);
        workflowService.ajouterEtape(organisationId, workflow.getId(), "Decision finale", WorkflowStageType.DECISION_FINALE, 4);
        workflowService.activerWorkflow(organisationId, workflow.getId());

        MatchingCriteriaRequest criteres = new MatchingCriteriaRequest("Criteres standard", 1.0, 0.5);
        MatchingCriteriaVersion versionCriteres = matchingService.createCriteria(criteres, organisationId);

        JobOfferRequest offre = new JobOfferRequest();
        offre.setTitle("Developpeur Java");
        offre.setDescription("Developpement d'applications Spring Boot");
        offre.setMissions("Developper des API REST, ecrire des tests");
        offre.setMinExperienceYears(1);
        offre.setLocation("Rabat");
        offre.setContractType(ContractType.CDI);
        offre.setCriteriaVersionId(versionCriteres.getId());

        JobOffer jobOffer = jobOfferService.createOffer(offre, organisationId);
        Long versionId = jobOfferService.getOfferVersions(jobOffer.getId(), organisationId).get(0).getId();

        RequiredCompetencyRequest javaRequis = new RequiredCompetencyRequest();
        javaRequis.setSkillId(java.getId());
        javaRequis.setExpectedLevel(ProficiencyLevel.INTERMEDIATE);
        javaRequis.setMandatory(true);
        javaRequis.setWeight(3.0);
        competencyService.addCompetency(versionId, javaRequis, organisationId);

        RequiredCompetencyRequest springRequis = new RequiredCompetencyRequest();
        springRequis.setSkillId(spring.getId());
        springRequis.setExpectedLevel(ProficiencyLevel.INTERMEDIATE);
        springRequis.setMandatory(false);
        springRequis.setWeight(2.0);
        competencyService.addCompetency(versionId, springRequis, organisationId);

        jobOfferService.publishOffer(jobOffer.getId(), organisationId);
    }




    private SkillCategory category(String name, String description) {
        SkillCategory category = new SkillCategory();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }



    private void skill(String name, SkillType type, SkillCategory category) {
        Skill skill = new Skill();
        skill.setName(name);
        skill.setType(type);
        skill.setCategory(category);
        skillRepository.save(skill);
    }



    private Utilisateur utilisateur(String email, String prenom, String nom, Organisation organisation, RoleType role) {
        Utilisateur utilisateur = new Utilisateur(null, email, passwordEncoder.encode("1234"),
                prenom, nom, true, LocalDateTime.now());
        utilisateur = utilisateurRepo.save(utilisateur);
        appartenanceRepo.save(new Appartenance(null, utilisateur, organisation, role, true, LocalDateTime.now()));
        return utilisateur;
    }
}
