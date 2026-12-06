
package com.talentbridge.talentbridge.repository;

import com.talentbridge.talentbridge.entity.ApplicationWorkflowHistorique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationWorkflowHistoriqueRepository extends JpaRepository<ApplicationWorkflowHistorique, Long> {

    List<ApplicationWorkflowHistorique> findByApplication_IdAndOrganisationId(Long applicationId, Long organisationId);

    long countByApplication_IdAndOrganisationId(Long applicationId, Long organisationId);

    List<ApplicationWorkflowHistorique> findByOrganisationId(Long organisationId);

    @Query("SELECT h.newStage.id, h.newStage.nom, h.newStage.ordre, COUNT(DISTINCT h.application.id) " +
            "FROM ApplicationWorkflowHistorique h " +
            "WHERE h.organisationId = :organisationId " +
            "GROUP BY h.newStage.id, h.newStage.nom, h.newStage.ordre " +
            "ORDER BY h.newStage.ordre")
    List<Object[]> statistiquesParEtape(@Param("organisationId") Long organisationId);
}
