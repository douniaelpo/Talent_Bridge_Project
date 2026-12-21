package com.talentbridge.service;

import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.repository.AppartenanceRepository;
import com.talentbridge.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UtilisateurConnecte {

    public static final String CANDIDAT = "CANDIDATE";
    public static final String RECRUTEUR = "RECRUITER";
    public static final String MANAGER = "COMPANY_MANAGER";
    public static final String ADMIN = "PLATFORM_ADMIN";
    public static final String EVALUATEUR = "EVALUATOR";

    private final UtilisateurRepository utilisateurRepo;
    private final AppartenanceRepository appartenanceRepo;





    public Appartenance getAppartenance(String... roles) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Utilisateur utilisateur = utilisateurRepo.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));

        for (Appartenance appartenance : appartenanceRepo.findByUtilisateurAndActiveTrue(utilisateur)) {
            for (String role : roles) {
                if (appartenance.getRole().getNomRole().equals(role)) {
                    return appartenance;
                }
            }
        }

        throw new AccessDeniedException("Acces refuse");
    }
}
