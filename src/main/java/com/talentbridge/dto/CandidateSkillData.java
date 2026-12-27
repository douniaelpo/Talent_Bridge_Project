package com.talentbridge.dto;

import com.talentbridge.enums.ProficiencyLevel;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateSkillData {

    private Long skillId;

    private ProficiencyLevel level;

    private Integer experienceYears;

}
