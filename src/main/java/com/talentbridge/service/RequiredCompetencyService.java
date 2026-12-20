package com.talentbridge.service;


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

public RequiredCompetencyService (RequiredCompetencyRepository repository , SkillRepository skillRepository , JobOfferVersionRepository versionRepository){
    this.repository = repository;
    this.skillRepository = skillRepository;
    this.versionRepository = versionRepository;
}
@Transactional
public RequiredCompetency addCompetency(Long versionId , RequiredCompetencyRequest request){
    JobOfferVersion version = versionRepository.findById(versionId).orElseThrow(() ->
                            new ResourceNotFoundException("Offer version not found")
    );

    // an old version must stay unchanged : only the current version can receive competencies
    if (!version.getVersionNumber().equals(version.getOffer().getCurrentVersionNumber())) {
        throw new BusinessRuleException("Only the current version of an offer can be modified");
    }

    Skill skill = skillRepository.findById(request.getSkillId()) .orElseThrow(() ->
            new ResourceNotFoundException("Skill not found")
    );

    if (repository.existsByOfferVersionIdAndSkillId(versionId, request.getSkillId())) {
        throw new BusinessRuleException("This skill is already required by this offer version");
    }

    RequiredCompetency competency = new RequiredCompetency();
    competency.setOfferVersion(version);
    competency.setSkill(skill);
    // from the recruiter's request
    competency.setExpectedLevel(request.getExpectedLevel());
    competency.setMandatory(request.isMandatory());
    competency.setWeight(request.getWeight());

    return repository.save(competency);

}

public List<RequiredCompetency> getCompetencies(Long versionId) {

    return repository.findByOfferVersionId(versionId);
}

}
