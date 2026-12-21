package com.talentbridge.service;

import com.talentbridge.dto.CandidateSkillData;
import com.talentbridge.entity.CandidateProfile;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidateSkillProvider {

    private final CandidateService candidateService;
    private final CompetenceCandidatService competenceService;
    private final ApplicationRepository applicationRepository;

    public CandidateSkillProvider(CandidateService candidateService,
                                  CompetenceCandidatService competenceService,
                                  ApplicationRepository applicationRepository) {
        this.candidateService = candidateService;
        this.competenceService = competenceService;
        this.applicationRepository = applicationRepository;
    }

    public List<CandidateSkillData> getCandidateSkills(Long candidateId, Long organisationId) {

        CandidateProfile profile = candidateService.findById(candidateId);

        if (!applicationRepository.existsByCandidat_IdAndOrganisationId(candidateId, organisationId)) {
            throw new ResourceNotFoundException("Candidate not found");
        }

        return competenceService.findByCandidateProfile(profile)
                .stream()
                .map(c -> new CandidateSkillData(
                        c.getCompetence().getId(),
                        c.getNiveau(),
                        c.getAnneeExperience()))
                .toList();
    }
}
