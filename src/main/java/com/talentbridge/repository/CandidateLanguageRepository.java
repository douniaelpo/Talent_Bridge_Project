package com.talentbridge.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.talentbridge.entity.CandidateLanguage;
import com.talentbridge.entity.CandidateProfile;

@Repository
public interface CandidateLanguageRepository extends JpaRepository<CandidateLanguage, Long> {
    List<CandidateLanguage> findByCandidateProfile(CandidateProfile candidateProfile);
}
