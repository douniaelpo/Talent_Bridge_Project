
package com.talentbridge.repository;

import com.talentbridge.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    List<Evaluation> findByApplication_Id(Long applicationId);

    List<Evaluation> findByEvaluateurId(Long evaluateurId);

    Optional<Evaluation> findByIdAndOrganisationId(Long id, Long organisationId);

    List<Evaluation> findByOrganisationIdAndApplication_Id(Long organisationId, Long applicationId);

    List<Evaluation> findByOrganisationIdAndEvaluateurId(Long organisationId, Long evaluateurId);

    List<Evaluation> findByOrganisationId(Long organisationId);

    boolean existsByApplication_IdAndWorkflowStage_Id(Long applicationId, Long workflowStageId);

    boolean existsByApplication_Id(Long applicationId);

    boolean existsByApplication_IdAndWorkflowStage_IdAndIdNot(Long applicationId, Long workflowStageId, Long evaluationId);
}
