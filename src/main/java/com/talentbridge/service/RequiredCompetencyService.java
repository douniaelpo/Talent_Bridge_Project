package com.talentbridge.service;


import com.talentbridge.dto.RequiredCompetencyRequest;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.entity.RequiredCompetency;
import com.talentbridge.entity.Skill;
import com.talentbridge.repository.JobOfferVersionRepository;
import com.talentbridge.repository.RequiredCompetencyRepository;
import com.talentbridge.repository.SkillRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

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
                            new RuntimeException("Offer version not found")
    );

    Skill skill = skillRepository.findById(request.getSkillId()) .orElseThrow(() ->
            new RuntimeException("Skill not found")
    );

    RequiredCompetency competency = new RequiredCompetency();
    competency.setOfferVersion(version);
    competency.setSkill(skill);
    // from the recruiter's request
    competency.setExpectedLevel(request.getExpectedLevel());
    competency.setMandatory(request.isMandatory());
    competency.setWeight(request.getWeight());

    return repository.save(competency);



}

}
