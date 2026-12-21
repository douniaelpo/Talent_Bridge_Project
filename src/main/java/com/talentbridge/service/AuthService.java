package com.talentbridge.service;

import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.talentbridge.dto.InscriptionDTO;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.Role;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.exception.EmailAlreadyExistsException;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.AppartenanceRepository;
import com.talentbridge.repository.OrganisationRepository;
import com.talentbridge.repository.RoleRepository;
import com.talentbridge.repository.UtilisateurRepository;

@Service
public class AuthService {
    private final UtilisateurRepository utilisateurs;
    private final OrganisationRepository organisations;
    private final RoleRepository roles;
    private final AppartenanceRepository appartenances;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UtilisateurRepository utilisateurs,
                       OrganisationRepository organisations,
                       RoleRepository roles,
                       AppartenanceRepository appartenances,
                       PasswordEncoder passwordEncoder) {
        this.utilisateurs = utilisateurs;
        this.organisations = organisations;
        this.roles = roles;
        this.appartenances = appartenances;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void inscrire(InscriptionDTO dto) {
        if (utilisateurs.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException("Cette adresse email existe déjà.");
        }

        Organisation organisation = organisations.findByCode(dto.getCodeOrganisation())
                .orElseThrow(() -> new ResourceNotFoundException("Organisation introuvable."));
        Role role = roles.findByNomRole("CANDIDATE")
                .orElseThrow(() -> new ResourceNotFoundException("Rôle CANDIDATE introuvable."));

        Utilisateur utilisateur = new Utilisateur(
                null,
                dto.getEmail(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getPrenom(),
                dto.getNom(),
                true,
                LocalDateTime.now()
        );
        utilisateurs.save(utilisateur);

        Appartenance appartenance = new Appartenance(
                null, utilisateur, organisation, role, true, LocalDateTime.now()
        );
        appartenances.save(appartenance);
    }
}
