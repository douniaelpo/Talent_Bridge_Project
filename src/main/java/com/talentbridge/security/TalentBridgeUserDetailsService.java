package com.talentbridge.security;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.repository.AppartenanceRepository;
import com.talentbridge.repository.UtilisateurRepository;

@Service
public class TalentBridgeUserDetailsService implements UserDetailsService {
    private final UtilisateurRepository utilisateurs;
    private final AppartenanceRepository appartenances;

    public TalentBridgeUserDetailsService(UtilisateurRepository utilisateurs,
                                          AppartenanceRepository appartenances) {
        this.utilisateurs = utilisateurs;
        this.appartenances = appartenances;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurs.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));

        List<SimpleGrantedAuthority> authorities = appartenances.findByUtilisateur(utilisateur)
                .stream()
                .filter(Appartenance::isActive)
                .map(a -> new SimpleGrantedAuthority("ROLE_" + a.getRole().getNomRole()))
                .toList();

        return User.withUsername(utilisateur.getEmail())
                .password(utilisateur.getPassword())
                .authorities(authorities)
                .disabled(!utilisateur.isEnabled())
                .build();
    }
}
