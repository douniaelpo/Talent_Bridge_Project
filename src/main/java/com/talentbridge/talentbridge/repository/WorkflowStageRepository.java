
package com.talentbridge.talentbridge.repository;

import com.talentbridge.talentbridge.entity.WorkflowStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowStageRepository extends JpaRepository<WorkflowStage, Long> {

    Optional<WorkflowStage> findFirstByWorkflow_IdOrderByOrdreAsc(Long workflowId);
    List<WorkflowStage> findByWorkflow_IdOrderByOrdreAsc(Long workflowId);

}
