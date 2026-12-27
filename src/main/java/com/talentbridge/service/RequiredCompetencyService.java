package com.talentbridge.service;

import com.talentbridge.enums.OfferStatus;
import com.talentbridge.entity.JobOffer;
import com.talentbridge.dto.RequiredCompetencyRequest;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.entity.RequiredCompetency;
import com.talentbridge.entity.Skill;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.JobOfferVersionRepository;
import com.talentbridge.repository.RequiredCompetencyRepository;
import com.talentbridge.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequiredCompetencyService {

    private final RequiredCompetencyRepository repository;
    private final SkillRepository skillRepository;
    private final JobOfferVersionRepository versionRepository;

    public RequiredCompetencyService(
            RequiredCompetencyRepository repository,
            SkillRepository skillRepository,
            JobOfferVersionRepository versionRepository) {

        this.repository = repository;
        this.skillRepository = skillRepository;
        this.versionRepository = versionRepository;
    }

    @Transactional
    public RequiredCompetency addCompetency(
            Long versionId,
            RequiredCompetencyRequest request,
            Long organizationId) {

        JobOfferVersion version = getEditableVersion(versionId, organizationId);

        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        if (repository.existsByOfferVersionIdAndSkillId(versionId, request.getSkillId())) {
            throw new BusinessRuleException("This skill is already required by this offer version");
        }

        RequiredCompetency competency = new RequiredCompetency();
        competency.setOfferVersion(version);
        competency.setSkill(skill);
        competency.setExpectedLevel(request.getExpectedLevel());
        competency.setMandatory(request.isMandatory());
        competency.setWeight(request.getWeight());

        return repository.save(competency);
    }

    @Transactional
    public void removeCompetency(Long versionId, Long competencyId, Long organizationId) {

        getEditableVersion(versionId, organizationId);

        RequiredCompetency competency = repository.findById(competencyId)
                .filter(c -> c.getOfferVersion().getId().equals(versionId))
                .orElseThrow(() -> new ResourceNotFoundException("Competency not found"));

        repository.delete(competency);
    }

    @Transactional(readOnly = true)
    public List<RequiredCompetency> getCompetencies(Long versionId, Long staffOrganizationId) {

        JobOfferVersion version = getVersion(versionId);
        JobOffer offer = version.getOffer();

        boolean owner = offer.getOrganisation().getId().equals(staffOrganizationId);
        boolean published = offer.getStatus() == OfferStatus.PUBLISHED
                && version.getVersionNumber().equals(offer.getCurrentVersionNumber());

        if (!owner && !published) {
            throw new ResourceNotFoundException("Offer version not found");
        }

        return repository.findByOfferVersionIdOrderByIdAsc(versionId);
    }

    private JobOfferVersion getVersion(Long versionId) {

        return versionRepository.findById(versionId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer version not found"));
    }

    private JobOfferVersion getEditableVersion(Long versionId, Long organizationId) {

        JobOfferVersion version = getVersion(versionId);
        JobOffer offer = version.getOffer();

        if (!offer.getOrganisation().getId().equals(organizationId)) {
            throw new ResourceNotFoundException("Offer version not found");
        }

        if (offer.getStatus() != OfferStatus.DRAFT
                || !version.getVersionNumber().equals(offer.getCurrentVersionNumber())) {
            throw new BusinessRuleException("Only the current draft version can be modified");
        }

        return version;
    }
}
