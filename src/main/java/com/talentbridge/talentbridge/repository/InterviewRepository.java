
package com.talentbridge.talentbridge.repository;

import com.talentbridge.talentbridge.entity.Interview;
import com.talentbridge.talentbridge.enums.InterviewStatut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByApplication_Id(Long applicationId);

    Optional<Interview> findByIdAndOrganisationId(Long id, Long organisationId);

    List<Interview> findByOrganisationId(Long organisationId);

    List<Interview> findByOrganisationIdAndApplication_Id(Long organisationId, Long applicationId);

    boolean existsByApplication_IdAndWorkflowStage_IdAndStatut(
            Long applicationId, Long workflowStageId, InterviewStatut statut);

    @Query("SELECT COUNT(i) > 0 FROM Interview i WHERE i.organisationId = :organisationId AND i.evaluateurId = :evaluateurId AND i.scheduledStart = :date AND i.statut = :statut AND i.horaireInterview < :horaireFin AND i.horaireFin > :horaireDebut AND (:interviewId IS NULL OR i.id <> :interviewId)")
    boolean existeConflitEvaluateur(@Param("organisationId") Long organisationId, @Param("evaluateurId") Long evaluateurId, @Param("date") LocalDate date, @Param("statut") InterviewStatut statut, @Param("horaireDebut") LocalTime horaireDebut, @Param("horaireFin") LocalTime horaireFin, @Param("interviewId") Long interviewId);

    @Query("SELECT COUNT(i) > 0 FROM Interview i WHERE i.organisationId = :organisationId AND i.application.candidatId = :candidatId AND i.scheduledStart = :date AND i.statut = :statut AND i.horaireInterview < :horaireFin AND i.horaireFin > :horaireDebut AND (:interviewId IS NULL OR i.id <> :interviewId)")
    boolean existeConflitCandidat(@Param("organisationId") Long organisationId, @Param("candidatId") Long candidatId, @Param("date") LocalDate date, @Param("statut") InterviewStatut statut, @Param("horaireDebut") LocalTime horaireDebut, @Param("horaireFin") LocalTime horaireFin, @Param("interviewId") Long interviewId);
}
