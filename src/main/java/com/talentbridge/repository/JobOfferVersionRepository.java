package com.talentbridge.repository;


import com.talentbridge.entity.JobOfferVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobOfferVersionRepository
        extends JpaRepository<JobOfferVersion, Long> {

    List<JobOfferVersion> findByOfferIdOrderByVersionNumberDesc(
            Long offerId
    );
 // this method might return a result, or it might return nothing
    Optional<JobOfferVersion> findByOfferIdAndVersionNumber(
            Long offerId,
            Integer versionNumber
    );

    List<JobOfferVersion> findByTitleContainingIgnoreCase(
            String title
    );

}