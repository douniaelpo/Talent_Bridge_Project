package com.talentbridge.repository;

import com.talentbridge.entity.Availability;
import com.talentbridge.enums.AvailabilityOwnerType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    List<Availability> findByOwnerIdAndOwnerType(Long ownerId, AvailabilityOwnerType ownerType);

    Optional<Availability> findByIdAndOwnerId(Long id, Long ownerId);

    @Query("SELECT COUNT(a) > 0 FROM Availability a WHERE a.owner.id = :ownerId AND a.ownerType = :ownerType " +
            "AND a.startDateTime <= :debut AND a.endDateTime >= :fin")
    boolean estDisponible(@Param("ownerId") Long ownerId,
                          @Param("ownerType") AvailabilityOwnerType ownerType,
                          @Param("debut") LocalDateTime debut,@Param("fin") LocalDateTime fin);



    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Availability a WHERE a.owner.id = :ownerId AND a.ownerType = :ownerType")
    List<Availability> verrouillerDisponibilites(@Param("ownerId") Long ownerId,
                                                 @Param("ownerType") AvailabilityOwnerType ownerType);
}
