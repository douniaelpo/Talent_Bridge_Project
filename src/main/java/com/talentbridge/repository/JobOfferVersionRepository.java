package com.talentbridge.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import com.talentbridge.entity.JobOfferVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobOfferVersionRepository
        extends JpaRepository<JobOfferVersion, Long> {

    List<JobOfferVersion> findByOfferIdOrderByVersionNumberDesc(
            Long offerId
    );

    Optional<JobOfferVersion> findByOfferIdAndVersionNumber(
            Long offerId,
            Integer versionNumber
    );

    @Query("""
            select v from JobOfferVersion v
            where v.offer.status = com.talentbridge.enums.OfferStatus.PUBLISHED
            and v.versionNumber = v.offer.currentVersionNumber
            and lower(v.title) like lower(concat('%', :keyword, '%'))
            """)
    List<JobOfferVersion> searchPublished(@Param("keyword") String keyword);

}
