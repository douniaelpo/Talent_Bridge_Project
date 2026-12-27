package com.talentbridge.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.talentbridge.dto.InscriptionDTO;
import com.talentbridge.dto.LoginDTO;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.enums.RoleType;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.repository.AppartenanceRepository;
import com.talentbridge.repository.UtilisateurRepository;
import com.talentbridge.security.JwtService;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurs;
    private final AppartenanceRepository appartenances;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UtilisateurRepository utilisateurs,
            AppartenanceRepository appartenances,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.utilisateurs = utilisateurs;
        this.appartenances = appartenances;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public void inscrire(InscriptionDTO dto) {

        if (utilisateurs.existsByEmail(dto.getEmail())) {
            throw new BusinessRuleException("Cette adresse email existe deja.");
        }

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
                null,
                RoleType.CANDIDATE,
                true,
                LocalDateTime.now()
        );

        appartenances.save(appartenance);
    }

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
            throw new BadCredentialsException("Ce compte est desactive.");
        }

        List<Appartenance> liste = appartenances.findByUtilisateurAndActiveTrue(utilisateur);

        if (liste.isEmpty()) {
            throw new BadCredentialsException("Aucune appartenance active.");
        }

        return jwtService.generateToken(utilisateur, liste.get(0));
    }
}
