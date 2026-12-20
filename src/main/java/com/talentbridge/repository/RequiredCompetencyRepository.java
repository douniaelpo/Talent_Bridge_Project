package com.talentbridge.repository;


import com.talentbridge.entity.RequiredCompetency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequiredCompetencyRepository
        extends JpaRepository<RequiredCompetency, Long> {

    List<RequiredCompetency> findByOfferVersionId(Long versionId);

    boolean existsByOfferVersionIdAndSkillId(Long versionId, Long skillId);

}
