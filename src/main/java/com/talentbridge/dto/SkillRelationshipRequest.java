package com.talentbridge.dto;

import com.talentbridge.enums.RelationshipType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SkillRelationshipRequest {

    @NotNull
    private Long sourceSkillId;

    @NotNull
    private Long targetSkillId;

    @NotNull
    private RelationshipType relationshipType;

}
