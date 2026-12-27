package com.talentbridge.repository;

import com.talentbridge.entity.Decision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DecisionRepository extends JpaRepository<Decision, Long> {

    boolean existsByApplication_Id(Long applicationId);

    Optional<Decision> findByApplication_IdAndOrganisationId(Long applicationId, Long organisationId);

    List<Decision> findByOrganisationId(Long organisationId);
}