package com.talentbridge.service;

import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.repository.RequiredCompetencyRepository;
import com.talentbridge.entity.RequiredCompetency;
import com.talentbridge.dto.JobOfferRequest;
import com.talentbridge.entity.JobOffer;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.entity.MatchingCriteriaVersion;
import com.talentbridge.enums.OfferStatus;
import com.talentbridge.repository.JobOfferRepository;
import com.talentbridge.repository.JobOfferVersionRepository;
import com.talentbridge.repository.OrganisationRepository;
import com.talentbridge.repository.MatchingCriteriaVersionRepository;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.MatchingResultRepository;
import com.talentbridge.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobOfferService {

    private final JobOfferRepository offerRepository;
    private final JobOfferVersionRepository versionRepository;
    private final RequiredCompetencyRepository competencyRepository;
    private final OrganisationRepository organisationRepository;
    private final MatchingCriteriaVersionRepository criteriaVersionRepository;
    private final ApplicationRepository applicationRepository;
    private final MatchingResultRepository resultRepository;

    public JobOfferService(
            JobOfferRepository offerRepository,
            JobOfferVersionRepository versionRepository,
            RequiredCompetencyRepository competencyRepository,
            OrganisationRepository organisationRepository,
            MatchingCriteriaVersionRepository criteriaVersionRepository,
            ApplicationRepository applicationRepository,
            MatchingResultRepository resultRepository) {

        this.offerRepository = offerRepository;
        this.versionRepository = versionRepository;
        this.competencyRepository = competencyRepository;
        this.organisationRepository = organisationRepository;
        this.criteriaVersionRepository = criteriaVersionRepository;
        this.applicationRepository = applicationRepository;
        this.resultRepository = resultRepository;
    }

    @Transactional
    public JobOffer createOffer(
            JobOfferRequest request,
            Long organizationId) {

        JobOffer offer = new JobOffer();

        offer.setOrganisation(organisationRepository.getReferenceById(organizationId));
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
        version.setCriteriaVersion(getCriteres(request.getCriteriaVersionId(), organizationId));

        versionRepository.save(version);

        return offer;
    }

    public List<JobOffer> getAllOffers(Long organizationId) {
        return offerRepository.findByOrganisationId(organizationId);
    }

    public JobOffer getOfferById(Long id, Long organizationId) {

        return offerRepository.findById(id)
                .filter(offer -> offer.getOrganisation().getId().equals(organizationId))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer not found")
                );
    }

    public List<JobOfferVersion> searchOffers(String keyword) {
        return versionRepository.searchPublished(keyword);
    }

    @Transactional
    public JobOfferVersion createNewVersion(
            Long offerId,
            JobOfferRequest request,
            Long organizationId) {

        JobOffer offer = getOfferById(offerId, organizationId);
        checkNotClosed(offer);

        JobOfferVersion previous = getCurrentVersion(offer);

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

        if (request.getCriteriaVersionId() != null) {
            version.setCriteriaVersion(getCriteres(request.getCriteriaVersionId(), organizationId));
        } else {
            version.setCriteriaVersion(previous.getCriteriaVersion());
        }

        versionRepository.save(version);

        for (RequiredCompetency old : competencyRepository.findByOfferVersionIdOrderByIdAsc(previous.getId())) {
            competencyRepository.save(new RequiredCompetency(
                    null,
                    version,
                    old.getSkill(),
                    old.getExpectedLevel(),
                    old.isMandatory(),
                    old.getWeight()));
        }

        offer.setCurrentVersionNumber(newVersionNumber);
        offer.setStatus(OfferStatus.DRAFT);

        offerRepository.save(offer);

        return version;
    }

    public List<JobOfferVersion> getOfferVersions(Long offerId, Long organizationId) {

        getOfferById(offerId, organizationId);

        return versionRepository
                .findByOfferIdOrderByVersionNumberDesc(offerId);
    }

    @Transactional
    public JobOffer publishOffer(Long offerId, Long organizationId) {

        JobOffer offer = getOfferById(offerId, organizationId);
        checkNotClosed(offer);

        if (competencyRepository.findByOfferVersionIdOrderByIdAsc(getCurrentVersion(offer).getId()).isEmpty()) {
            throw new BusinessRuleException("Add at least one competency before publishing");
        }

        offer.setStatus(OfferStatus.PUBLISHED);

        return offerRepository.save(offer);
    }

    @Transactional
    public JobOffer unpublishOffer(Long offerId, Long organizationId) {

        JobOffer offer = getOfferById(offerId, organizationId);

        if (offer.getStatus() != OfferStatus.PUBLISHED) {
            throw new BusinessRuleException("This offer is not published");
        }

        offer.setStatus(OfferStatus.DRAFT);

        return offerRepository.save(offer);
    }

    @Transactional
    public void deleteOffer(Long offerId, Long organizationId) {

        JobOffer offer = getOfferById(offerId, organizationId);

        if (applicationRepository.existsByOffreVersion_Offer_Id(offerId)) {
            throw new BusinessRuleException("Des candidats ont postule a cette offre : depubliez-la au lieu de la supprimer");
        }

        for (JobOfferVersion version : versionRepository.findByOfferIdOrderByVersionNumberDesc(offerId)) {
            resultRepository.deleteAll(resultRepository.findByOfferVersionIdOrderByTotalScoreDesc(version.getId()));
            competencyRepository.deleteAll(competencyRepository.findByOfferVersionIdOrderByIdAsc(version.getId()));
            versionRepository.delete(version);
        }

        offerRepository.delete(offer);
    }

    private JobOfferVersion getCurrentVersion(JobOffer offer) {

        return versionRepository
                .findByOfferIdAndVersionNumber(offer.getId(), offer.getCurrentVersionNumber())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer version not found")
                );
    }

    private void checkNotClosed(JobOffer offer) {

        if (offer.getStatus() == OfferStatus.CLOSED) {
            throw new BusinessRuleException("This offer is closed");
        }
    }

    private MatchingCriteriaVersion getCriteres(Long criteriaVersionId, Long organizationId) {

        if (criteriaVersionId == null) {
            return null;
        }

        return criteriaVersionRepository.findById(criteriaVersionId)
                .filter(v -> v.getCriteria().getOrganisation().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Criteria version not found"));
    }
}
