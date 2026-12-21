package com.talentbridge.service;

import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.enums.RoleType;
import com.talentbridge.repository.AppartenanceRepository;
import com.talentbridge.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UtilisateurConnecte {

    private final UtilisateurRepository utilisateurRepo;
    private final AppartenanceRepository appartenanceRepo;





    public Appartenance getAppartenance(RoleType... roles) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Utilisateur utilisateur = utilisateurRepo.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));

        for (Appartenance appartenance : appartenanceRepo.findByUtilisateurAndActiveTrue(utilisateur)) {

            if (appartenance.getOrganisation() != null && !appartenance.getOrganisation().isActive()) {
                continue;
            }

            for (RoleType role : roles) {
                if (appartenance.getRole() == role) {
                    return appartenance;
                }
            }
        }

        throw new AccessDeniedException("Acces refuse");
    }
}
