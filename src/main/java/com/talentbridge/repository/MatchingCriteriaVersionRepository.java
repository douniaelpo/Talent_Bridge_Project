package com.talentbridge.repository;

import com.talentbridge.entity.MatchingCriteriaVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchingCriteriaVersionRepository extends JpaRepository<MatchingCriteriaVersion, Long> {
    List<MatchingCriteriaVersion> findByCriteriaIdOrderByVersionNumberDesc(Long criteriaId);

    List<MatchingCriteriaVersion> findByCriteriaOrganisationIdOrderByIdDesc(Long organisationId);
}
