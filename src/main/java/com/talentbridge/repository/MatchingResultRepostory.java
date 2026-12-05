package com.talentbridge.repository;


import com.talentbridge.entity.MatchingResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchingResultRepostory extends JpaRepository<MatchingResult, Long > {
    List<MatchingResult> findByCandidateId(Long candidateId);
    List<MatchingResult> findByOfferVersion(Long offerVersionId);
}
