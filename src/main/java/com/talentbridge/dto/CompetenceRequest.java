package com.talentbridge.dto;


import com.talentbridge.enums.ProficiencyLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompetenceRequest {
    private Long skillId;
    private ProficiencyLevel niveau;
    private Integer anneeExperience;
}
