package com.talentbridge.service;

import com.talentbridge.dto.CandidateSkillData;
import com.talentbridge.enums.ProficiencyLevel;
import org.springframework.stereotype.Service;

import java.util.List;

/*
 * TEMPORARY STUB for Postman testing.
 * Member 1's real implementation (CandidateCompetencesService / CandidateProfile) does not exist yet,
 * so MatchingService had no CandidateSkillProvider bean and the app could not start.
 * This stub returns the same fake skills for ANY candidateId.
 * Skill ids refer to the DataSeeder catalogue (1 = Java, 2 = Python, 3 = JavaScript, 4 = SQL, 5 = Spring Boot ...).
 * When member 1 is done: delete this stub and restore the commented implementation below.
 */
@Service
public class CandidateSkillProviderImpl implements CandidateSkillProvider {

    @Override
    public List<CandidateSkillData> getCandidateSkills(Long candidateId) {
        return List.of(
                new CandidateSkillData(1L, ProficiencyLevel.ADVANCED, 4),
                new CandidateSkillData(2L, ProficiencyLevel.INTERMEDIATE, 2),
                new CandidateSkillData(4L, ProficiencyLevel.BEGINNER, 1),
                new CandidateSkillData(5L, ProficiencyLevel.INTERMEDIATE, 2)
        );
    }
}

// =====================================================================================
// ORIGINAL IMPLEMENTATION (member 1 dependent) - kept commented until member 1 delivers
// =====================================================================================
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