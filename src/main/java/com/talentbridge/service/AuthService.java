package com.talentbridge.service;

import java.time.LocalDateTime;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.talentbridge.dto.InscriptionDTO;
import com.talentbridge.dto.LoginDTO;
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
import com.talentbridge.security.JwtService;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurs;
    private final OrganisationRepository organisations;
    private final RoleRepository roles;
    private final AppartenanceRepository appartenances;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UtilisateurRepository utilisateurs,
            OrganisationRepository organisations,
            RoleRepository roles,
            AppartenanceRepository appartenances,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.utilisateurs = utilisateurs;
        this.organisations = organisations;
        this.roles = roles;
        this.appartenances = appartenances;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // INSCRIPTION
    @Transactional
    public void inscrire(InscriptionDTO dto) {

        if (utilisateurs.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Cette adresse email existe déjà."
            );
        }

        Organisation organisation = organisations.findByCode(dto.getCodeOrganisation())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Organisation introuvable.")
                );

        Role role = roles.findByNomRole("CANDIDATE")
                .orElseThrow(() ->
                        new ResourceNotFoundException("Rôle CANDIDATE introuvable.")
                );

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
                null,
                utilisateur,
                organisation,
                role,
                true,
                LocalDateTime.now()
        );

        appartenances.save(appartenance);
    }

    // CONNEXION
    @Transactional(readOnly = true)
    public String connecter(LoginDTO dto) {

        Utilisateur utilisateur = utilisateurs.findByEmail(dto.getEmail())
                .orElseThrow(() ->
                        new BadCredentialsException("Email ou mot de passe incorrect.")
                );

        if (!passwordEncoder.matches(dto.getPassword(), utilisateur.getPassword())) {
            throw new BadCredentialsException("Email ou mot de passe incorrect.");
        }

        if (!utilisateur.isEnabled()) {
            throw new BadCredentialsException("Ce compte est désactivé.");
        }

        Organisation organisation = organisations.findByCode(dto.getCodeOrganisation())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Organisation introuvable.")
                );

        Appartenance appartenance = appartenances
                .findByUtilisateurAndOrganisationAndActiveTrue(utilisateur, organisation)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Aucune appartenance active à cette organisation."
                        )
                );

        return jwtService.generateToken(utilisateur, appartenance);
    }
}