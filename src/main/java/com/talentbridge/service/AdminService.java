package com.talentbridge.service;

import com.talentbridge.dto.MembreRequest;
import com.talentbridge.dto.OrganisationRequest;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.enums.RoleType;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.AppartenanceRepository;
import com.talentbridge.repository.OrganisationRepository;
import com.talentbridge.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final OrganisationRepository organisationRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final AppartenanceRepository appartenanceRepo;
    private final PasswordEncoder passwordEncoder;




    public List<Organisation> getOrganisations() {
        return organisationRepo.findAll();
    }



    public Organisation getOrganisation(Long id) {
        return organisationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation introuvable"));
    }



    @Transactional
    public Organisation creerOrganisation(OrganisationRequest request) {

        if (request.getNomEntreprise() == null || request.getNomEntreprise().isBlank()
                || request.getCode() == null || request.getCode().isBlank()) {
            throw new BusinessRuleException("Le nom et le code sont obligatoires");
        }

        if (organisationRepo.existsByCode(request.getCode())) {
            throw new BusinessRuleException("Ce code est deja utilise");
        }

        Organisation organisation = new Organisation();
        organisation.setNomEntreprise(request.getNomEntreprise());
        organisation.setCode(request.getCode());
        organisation.setActive(true);
        organisation.setDateCreation(LocalDateTime.now());

        return organisationRepo.save(organisation);
    }



    @Transactional
    public Organisation changerEtatOrganisation(Long id) {
        Organisation organisation = getOrganisation(id);
        organisation.setActive(!organisation.isActive());
        return organisationRepo.save(organisation);
    }




    public List<Appartenance> getMembres(Organisation organisation) {
        return appartenanceRepo.findByOrganisation(organisation);
    }



    @Transactional
    public Appartenance ajouterMembre(Organisation organisation, MembreRequest request) {

        if (request.getRole() == null || request.getRole() == RoleType.CANDIDATE || request.getRole() == RoleType.PLATFORM_ADMIN) {
            throw new BusinessRuleException("Role invalide pour un membre d'entreprise");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BusinessRuleException("L'email est obligatoire");
        }

        Utilisateur utilisateur = utilisateurRepo.findByEmail(request.getEmail()).orElse(null);

        if (utilisateur == null) {

            if (request.getPassword() == null || request.getPassword().isBlank()) {
                throw new BusinessRuleException("Le mot de passe est obligatoire pour un nouveau compte");
            }

            utilisateur = utilisateurRepo.save(new Utilisateur(null, request.getEmail(),
                    passwordEncoder.encode(request.getPassword()), request.getPrenom(), request.getNom(),
                    true, LocalDateTime.now()));
        }

        Appartenance appartenance = appartenanceRepo.findByUtilisateurAndOrganisation(utilisateur, organisation)
                .orElse(new Appartenance());

        appartenance.setUtilisateur(utilisateur);
        appartenance.setOrganisation(organisation);
        appartenance.setRole(request.getRole());
        appartenance.setActive(true);
        appartenance.setDateCreation(LocalDateTime.now());

        return appartenanceRepo.save(appartenance);
    }



    @Transactional
    public Appartenance changerEtatMembre(Long appartenanceId, Organisation organisation) {

        Appartenance appartenance = appartenanceRepo.findById(appartenanceId)
                .filter(a -> a.getOrganisation() != null && a.getOrganisation().getId().equals(organisation.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Membre introuvable"));

        appartenance.setActive(!appartenance.isActive());

        return appartenanceRepo.save(appartenance);
    }
}
