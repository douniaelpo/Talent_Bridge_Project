package com.talentbridge.repository;

import com.talentbridge.entity.MatchingResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchingResultRepository extends JpaRepository<MatchingResult, Long> {
    List<MatchingResult> findByCandidatIdAndOrganisationId(Long candidatId, Long organisationId);

    List<MatchingResult> findByOfferVersionIdOrderByTotalScoreDesc(Long offerVersionId);
}
