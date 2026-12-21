package com.talentbridge.config;

import com.talentbridge.entity.*;
import com.talentbridge.enums.RoleType;
import com.talentbridge.enums.SkillType;
import com.talentbridge.repository.*;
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
    private final PasswordEncoder passwordEncoder;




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
        candidateProfileRepo.save(profil);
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
