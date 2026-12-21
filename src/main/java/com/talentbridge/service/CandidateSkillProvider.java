package com.talentbridge.service;

import com.talentbridge.dto.CandidateSkillData;

import java.util.List;

public interface CandidateSkillProvider {

    List<CandidateSkillData> getCandidateSkills(Long candidateId, Long organisationId);

}
