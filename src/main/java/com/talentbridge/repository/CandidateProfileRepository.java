package com.talentbridge.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.talentbridge.entity.CandidateProfile;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.Utilisateur;

@Repository
public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, Long> {
    Optional<CandidateProfile> findByUtilisateur(Utilisateur utilisateur);
    List<CandidateProfile> findByOrganisation(Organisation organisation);
}
