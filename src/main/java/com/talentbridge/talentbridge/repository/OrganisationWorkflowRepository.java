
package com.talentbridge.talentbridge.repository;

import com.talentbridge.talentbridge.entity.OrganisationWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganisationWorkflowRepository extends JpaRepository<OrganisationWorkflow, Long> {

    List<OrganisationWorkflow> findByOrganisationId(Long organisationId);

    Optional<OrganisationWorkflow> findByIdAndOrganisationId(Long id, Long organisationId);

    Optional<OrganisationWorkflow> findByOrganisationIdAndVersionNumber(Long organisationId, Integer versionNumber);

    boolean existsByOrganisationIdAndVersionNumber(Long organisationId, Integer versionNumber);

    Optional<OrganisationWorkflow> findByOrganisationIdAndActiveTrue(Long organisationId);
}
