package com.talentbridge.dto;

import com.talentbridge.enums.ProficiencyLevel;
import lombok.*;

// What the matching needs to know about one competency of a candidate (data comes from member 1's module)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateSkillData {

    private Long skillId;

    private ProficiencyLevel level;

    private Integer experienceYears;

}
