package com.talentbridge.dto;

import com.talentbridge.enums.ProficiencyLevel;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RequiredCompetencyRequest {
    @NotNull
    private Long skillId;

    @NotNull
    private ProficiencyLevel expectedLevel;

    private boolean mandatory;

    @NotNull
    @DecimalMin("0.0")
    private Double weight;





}
