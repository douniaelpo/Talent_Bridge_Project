package com.talentbridge.dto;

import com.talentbridge.enums.ProficiencyLevel;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;
// recruiter sends infos to the backend
//data sent by someone to the backend
// rules that recieved data must respect ( when recieving a request)

// Why not just put this in entity?? bc this one recieves info from the recruiter , the entity represents the infos stord in the db
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RequiredCompetencyRequest {
    @NotNull
    private Long skillId; //recuiter must provide an id of the skill being requested

    @NotNull
    private ProficiencyLevel expectedLevel; //enum

    private boolean mandatory;// whether this skill is mendatory or ot

    @NotNull
    @DecimalMin("0.0") // how much this competency contributes in the matching score
    private Double weight;





}
