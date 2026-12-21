package com.talentbridge.config;

import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.CandidateProfile;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.Role;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.repository.AppartenanceRepository;
import com.talentbridge.repository.CandidateProfileRepository;
import com.talentbridge.repository.OrganisationRepository;
import com.talentbridge.repository.RoleRepository;
import com.talentbridge.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// donnees de test pour pouvoir se connecter aux pages (mot de passe : 1234)
// ne s'execute que si la table des roles est vide
@Component
@RequiredArgsConstructor
public class DemoDataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepo;
    private final OrganisationRepository organisationRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final AppartenanceRepository appartenanceRepo;
    private final CandidateProfileRepository candidateProfileRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (roleRepo.count() > 0) {
            return;
        }

        Role candidat = role("CANDIDATE", "Candidat");
        Role recruteur = role("RECRUITER", "Recruteur");
        Role manager = role("COMPANY_MANAGER", "Responsable d'entreprise");
        Role evaluateur = role("EVALUATOR", "Evaluateur technique");
        role("PLATFORM_ADMIN", "Administrateur de la plateforme");

        Organisation atlas = new Organisation();
        atlas.setNomEntreprise("Atlas Digital");
        atlas.setCode("ATLAS");
        atlas = organisationRepo.save(atlas);

        utilisateur("manager@atlas.ma", "Karim", "Bennani", atlas, manager);
        utilisateur("recruteur@atlas.ma", "Salma", "Idrissi", atlas, recruteur);
        utilisateur("evaluateur@atlas.ma", "Omar", "Tazi", atlas, evaluateur);
        Utilisateur yassine = utilisateur("candidat@atlas.ma", "Yassine", "Alami", atlas, candidat);

        CandidateProfile profil = new CandidateProfile();
        profil.setUtilisateur(yassine);
        profil.setOrganisation(atlas);
        profil.setTitreProfessionnel("Developpeur Java junior");
        profil.setLocalisation("Rabat");
        candidateProfileRepo.save(profil);
    }

    private Role role(String nom, String description) {
        Role role = new Role();
        role.setNomRole(nom);
        role.setDescription(description);
        return roleRepo.save(role);
    }

    private Utilisateur utilisateur(String email, String prenom, String nom, Organisation organisation, Role role) {
        Utilisateur utilisateur = new Utilisateur(null, email, passwordEncoder.encode("1234"),
                prenom, nom, true, LocalDateTime.now());
        utilisateur = utilisateurRepo.save(utilisateur);

        appartenanceRepo.save(new Appartenance(null, utilisateur, organisation, role, true, LocalDateTime.now()));
        return utilisateur;
    }
}
