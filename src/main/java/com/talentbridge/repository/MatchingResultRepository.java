package com.talentbridge.repository;

import com.talentbridge.entity.MatchingResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchingResultRepository extends JpaRepository<MatchingResult, Long> {
    List<MatchingResult> findByCandidateIdAndOrganizationId(Long candidateId, Long organizationId);

    List<MatchingResult> findByOfferVersionIdOrderByTotalScoreDesc(Long offerVersionId);
}
