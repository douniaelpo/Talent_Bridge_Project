
package com.talentbridge.repository;

import com.talentbridge.entity.Interview;
import com.talentbridge.enums.InterviewStatut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {



    Optional<Interview> findByIdAndOrganisationId(Long id, Long organisationId);

    List<Interview> findByOrganisationId(Long organisationId);

    List<Interview> findByOrganisationIdAndApplication_Id(Long organisationId, Long applicationId);

    boolean existsByApplication_IdAndStatut(Long applicationId, InterviewStatut statut);

    boolean existsByApplication_IdAndWorkflowStage_IdAndStatut(
            Long applicationId, Long workflowStageId, InterviewStatut statut);




    @Query("SELECT COUNT(i) > 0 FROM Interview i"+
            " WHERE i.evaluateur.id = :evaluateurId"+
            " AND i.scheduledStart = :date "+
            "AND i.statut = :statut "+
            "AND i.horaireInterview < :horaireFin "+
            "AND i.horaireFin > :horaireDebut AND"+
            " (:interviewId IS NULL OR i.id <> :interviewId)")

    boolean existeConflitEvaluateur(@Param("evaluateurId") Long evaluateurId,
                                    @Param("date") LocalDate date, @Param("statut") InterviewStatut statut,
                                    @Param("horaireDebut") LocalTime horaireDebut,
                                    @Param("horaireFin") LocalTime horaireFin, @Param("interviewId") Long interviewId);






    @Query("SELECT COUNT(i) > 0 FROM Interview i"+
            " WHERE i.application.candidat.id = :candidatId"+
            " AND i.scheduledStart = :date "+
            "AND i.statut = :statut " +
            "AND i.horaireInterview < :horaireFin " +
            "AND i.horaireFin > :horaireDebut " +
            "AND (:interviewId IS NULL OR i.id <> :interviewId)")
    boolean existeConflitCandidat(@Param("candidatId") Long candidatId,
                                  @Param("date") LocalDate date,
                                  @Param("statut") InterviewStatut statut,
                                  @Param("horaireDebut") LocalTime horaireDebut,
                                  @Param("horaireFin") LocalTime horaireFin,
                                  @Param("interviewId") Long interviewId);
}
