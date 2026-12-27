package com.talentbridge.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.talentbridge.entity.PolitiqueConservation;

@Repository
public interface PolitiqueConservationRepository extends JpaRepository<PolitiqueConservation, Long> {
    List<PolitiqueConservation> findByActiveTrue();
    List<PolitiqueConservation> findByDataType(String dataType);
    Optional<PolitiqueConservation> findFirstByOrganisationIdAndActiveTrue(Long organisationId);
}
