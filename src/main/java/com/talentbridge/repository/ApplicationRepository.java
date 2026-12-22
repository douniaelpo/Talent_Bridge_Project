
package com.talentbridge.repository;

import com.talentbridge.entity.Application;
import com.talentbridge.enums.ApplicationStatut;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByCandidatId(Long candidatId);

    List<Application> findByStatut(ApplicationStatut statut);

    long countAllByStatut(ApplicationStatut statut);

    List<Application> findByOrganisationId(Long organisationId);

    Optional<Application> findByIdAndOrganisationId(Long id, Long organisationId);

    List<Application> findByOrganisationIdAndCandidatId(Long organisationId, Long candidatId);

    List<Application> findByOrganisationIdAndStatut(Long organisationId, ApplicationStatut statut);

    long countByOrganisationId(Long organisationId);

    long countByOrganisationIdAndStatut(Long organisationId, ApplicationStatut statut);

    boolean existsByIdAndOrganisationId(Long id, Long organisationId);

    boolean existsByCandidat_IdAndOffreVersion_Offer_Id(Long candidatId, Long offerId);

    boolean existsByCandidat_IdAndOrganisationId(Long candidatId, Long organisationId);

    boolean existsByOffreVersion_Offer_Id(Long offerId);

    List<Application> findByOrganisationIdAndAnonymiseFalseAndStatutInAndApplicationDateBefore(
            Long organisationId, List<ApplicationStatut> statuts, LocalDateTime date);
}
