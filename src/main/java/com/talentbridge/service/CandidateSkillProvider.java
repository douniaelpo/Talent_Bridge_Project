package com.talentbridge.service;

import com.talentbridge.dto.CandidateSkillData;

import java.util.List;

// Contract between member 2 (matching) and member 1 (candidate profiles)
public interface CandidateSkillProvider {

    List<CandidateSkillData> getCandidateSkills(Long candidateId);

}
