package com.talentbridge.talentbridge.repository;

import com.talentbridge.talentbridge.entity.Decision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DecisionRepository extends JpaRepository<Decision, Long> {

    boolean existsByApplication_Id(Long applicationId);

    List<Decision> findByOrganisationId(Long organisationId);
}