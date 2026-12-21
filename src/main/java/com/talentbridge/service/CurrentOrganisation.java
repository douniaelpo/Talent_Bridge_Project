package com.talentbridge.service;

import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.repository.AppartenanceRepository;
import com.talentbridge.repository.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Component
public class CurrentOrganisation {

    private static final Set<String> STAFF_ROLES =
            Set.of("RECRUITER", "COMPANY_MANAGER", "PLATFORM_ADMIN");

    private final UtilisateurRepository utilisateurs;
    private final AppartenanceRepository appartenances;

    public CurrentOrganisation(UtilisateurRepository utilisateurs,
                               AppartenanceRepository appartenances) {
        this.utilisateurs = utilisateurs;
        this.appartenances = appartenances;
    }

    public Optional<Long> findStaffId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur utilisateur = utilisateurs.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Unknown user"));

        return appartenances.findByUtilisateur(utilisateur)
                .stream()
                .filter(Appartenance::isActive)
                .filter(a -> STAFF_ROLES.contains(a.getRole().getNomRole()))
                .map(a -> a.getOrganisation().getId())
                .findFirst();
    }

    public Long staffId() {
        return findStaffId()
                .orElseThrow(() -> new AccessDeniedException("Recruiter access required"));
    }
}
