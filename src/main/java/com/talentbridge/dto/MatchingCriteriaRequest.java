package com.talentbridge.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

// name is only used when the criteria is created, a new version only needs the multipliers
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchingCriteriaRequest {

    private String name;

    @NotNull
    @DecimalMin("0.0")
    private Double mandatorySkillMultiplier;

    @NotNull
    @DecimalMin("0.0")
    private Double optionalSkillMultiplier;

}
