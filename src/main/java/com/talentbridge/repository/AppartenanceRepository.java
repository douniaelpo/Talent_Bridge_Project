package com.talentbridge.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.Utilisateur;
import java.util.Optional;

@Repository
public interface AppartenanceRepository extends JpaRepository<Appartenance, Long> {
    List<Appartenance> findByUtilisateur(Utilisateur utilisateur);
    List<Appartenance> findByUtilisateurAndActiveTrue(Utilisateur utilisateur);
    List<Appartenance> findByOrganisation(Organisation organisation);

    Optional<Appartenance> findByUtilisateurAndOrganisation(Utilisateur utilisateur, Organisation organisation);
    Optional<Appartenance> findByUtilisateurAndOrganisationAndActiveTrue(
            Utilisateur utilisateur,
            Organisation organisation
    );

}

