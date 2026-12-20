package com.talentbridge.service;


import com.talentbridge.dto.JobOfferRequest;
import com.talentbridge.entity.JobOffer;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.enums.OfferStatus;
import com.talentbridge.repository.JobOfferRepository;
import com.talentbridge.repository.JobOfferVersionRepository;
import com.talentbridge.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobOfferService {

    private final JobOfferRepository offerRepository;
    private final JobOfferVersionRepository versionRepository;

    public JobOfferService(
            JobOfferRepository offerRepository,
            JobOfferVersionRepository versionRepository) {

        this.offerRepository = offerRepository;
        this.versionRepository = versionRepository;
    }

    @Transactional
    public JobOffer createOffer(
            JobOfferRequest request,
            Long organizationId) {

        JobOffer offer = new JobOffer();

        offer.setOrganizationId(organizationId);
        offer.setStatus(OfferStatus.DRAFT);
        offer.setCurrentVersionNumber(1);
        offer.setCreatedAt(LocalDateTime.now());

        offer = offerRepository.save(offer);

        JobOfferVersion version = new JobOfferVersion();

        version.setOffer(offer);
        version.setVersionNumber(1);
        version.setTitle(request.getTitle());
        version.setDescription(request.getDescription());
        version.setMissions(request.getMissions());
        version.setMinExperienceYears(
                request.getMinExperienceYears()
        );
        version.setLocation(request.getLocation());
        version.setContractType(request.getContractType());

        versionRepository.save(version);

        return offer;
    }

    public List<JobOffer> getAllOffers() {
        return offerRepository.findAll();
    }

    public JobOffer getOfferById(Long id) {

        return offerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer not found")
                );
    }

    public List<JobOfferVersion> searchOffers(String keyword) {

        return versionRepository
                .findByTitleContainingIgnoreCase(keyword);
    }

    @Transactional
    public JobOfferVersion createNewVersion(
            Long offerId,
            JobOfferRequest request) {

        JobOffer offer = getOfferById(offerId);

        int newVersionNumber =
                offer.getCurrentVersionNumber() + 1;

        JobOfferVersion version = new JobOfferVersion();

        version.setOffer(offer);
        version.setVersionNumber(newVersionNumber);
        version.setTitle(request.getTitle());
        version.setDescription(request.getDescription());
        version.setMissions(request.getMissions());
        version.setMinExperienceYears(
                request.getMinExperienceYears()
        );
        version.setLocation(request.getLocation());
        version.setContractType(request.getContractType());

        versionRepository.save(version);

        offer.setCurrentVersionNumber(newVersionNumber);

        offerRepository.save(offer);

        return version;
    }

    public List<JobOfferVersion> getOfferVersions(Long offerId) {

        return versionRepository
                .findByOfferIdOrderByVersionNumberDesc(offerId);
    }

    public JobOffer publishOffer(Long offerId) {

        JobOffer offer = getOfferById(offerId);

        offer.setStatus(OfferStatus.PUBLISHED);

        return offerRepository.save(offer);
    }
}