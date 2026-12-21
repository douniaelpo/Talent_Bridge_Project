package com.talentbridge.service;

import com.talentbridge.dto.CandidateSkillData;
import com.talentbridge.entity.CandidateProfile;
import com.talentbridge.enums.ProficiencyLevel;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class CandidateSkillProviderImpl implements CandidateSkillProvider {

    private final CandidateService candidateService;
    private final CompetenceCandidatService competenceService;

    public CandidateSkillProviderImpl(CandidateService candidateService,
                                      CompetenceCandidatService competenceService) {
        this.candidateService = candidateService;
        this.competenceService = competenceService;
    }

    @Override
    public List<CandidateSkillData> getCandidateSkills(Long candidateId, Long organisationId) {

        CandidateProfile profile = candidateService.findById(candidateId);

        if (!profile.getOrganisation().getId().equals(organisationId)) {
            throw new ResourceNotFoundException("Candidate not found");
        }

        return competenceService.findByCandidateProfile(profile)
                .stream()
                .map(c -> new CandidateSkillData(
                        c.getCompetenceId(),
                        toLevel(c.getNiveau()),
                        c.getAnneeExperience()))
                .toList();
    }

    private ProficiencyLevel toLevel(String niveau) {

        String value = niveau == null ? "" : Normalizer.normalize(niveau, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toUpperCase(Locale.ROOT);

        return switch (value) {
            case "BEGINNER", "DEBUTANT" -> ProficiencyLevel.BEGINNER;
            case "INTERMEDIATE", "INTERMEDIAIRE" -> ProficiencyLevel.INTERMEDIATE;
            case "ADVANCED", "AVANCE" -> ProficiencyLevel.ADVANCED;
            case "EXPERT" -> ProficiencyLevel.EXPERT;
            default -> throw new BusinessRuleException("Unknown proficiency level: " + niveau);
        };
    }
}
