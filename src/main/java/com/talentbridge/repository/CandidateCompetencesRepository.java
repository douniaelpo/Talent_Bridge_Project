package com.talentbridge.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.talentbridge.entity.CandidateCompetences;
import com.talentbridge.entity.CandidateProfile;

@Repository
public interface CandidateCompetencesRepository extends JpaRepository<CandidateCompetences, Long> {
    List<CandidateCompetences> findByCandidateProfile(CandidateProfile candidateProfile);
    List<CandidateCompetences> findByCompetenceId(Long competenceId);
}
