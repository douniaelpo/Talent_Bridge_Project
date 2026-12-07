/*
package com.talentbridge.service;

import com.talentbridge.dto.CandidateSkillData;
import com.talentbridge.entity.CandidateCompetences;
import com.talentbridge.entity.CandidateProfile;
import com.talentbridge.enums.ProficiencyLevel;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// The only class of my module that touches member 1's code (CandidateCompetencesService / CandidateProfile)

@Service
public class CandidateSkillProviderImpl implements CandidateSkillProvider {

    @PersistenceContext
    private EntityManager entityManager;

    private final CandidateCompetencesService candidateCompetencesService;

    public CandidateSkillProviderImpl(CandidateCompetencesService candidateCompetencesService) {
        this.candidateCompetencesService = candidateCompetencesService;
    }

    @Override
    public List<CandidateSkillData> getCandidateSkills(Long candidateId) {

        CandidateProfile profil = entityManager.find(CandidateProfile.class, candidateId);

        if (profil == null) {
            throw new ResourceNotFoundException("Candidate not found");
        }

        List<CandidateSkillData> result = new ArrayList<>();

        for (CandidateCompetences c : candidateCompetencesService.chercherParCandidat(profil)) {
            result.add(new CandidateSkillData(
                    c.getCompetenceId(),
                    toLevel(c.getNiveau()),
                    c.getAnneeExperience()
            ));
        }

        return result;
    }

    // member 1 stores the level as a String : this is the ONLY place to change once the team agrees on the level values
    private ProficiencyLevel toLevel(String niveau) {

        try {
            return ProficiencyLevel.valueOf(niveau.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new BusinessRuleException("Unknown proficiency level : " + niveau);
        }
    }
}


 */