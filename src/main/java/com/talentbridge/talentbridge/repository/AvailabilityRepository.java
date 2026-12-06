package com.talentbridge.talentbridge.repository;

import com.talentbridge.talentbridge.entity.Availability;
import com.talentbridge.talentbridge.enums.AvailabilityOwnerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    List<Availability> findByOrganisationIdAndOwnerIdAndOwnerType(Long organisationId, Long ownerId, AvailabilityOwnerType ownerType);

    Optional<Availability> findByIdAndOrganisationId(Long id, Long organisationId);

    @Query("SELECT COUNT(a) > 0 FROM Availability a WHERE a.organisationId = :organisationId AND a.ownerId = :ownerId AND a.ownerType = :ownerType AND a.startDateTime <= :debut AND a.endDateTime >= :fin")
    boolean estDisponible(@Param("organisationId") Long organisationId, @Param("ownerId") Long ownerId,
                          @Param("ownerType")AvailabilityOwnerType ownerType,
                          @Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);
}