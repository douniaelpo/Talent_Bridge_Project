package com.talentbridge.dto;


import com.talentbridge.enums.DecisionType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DecisionRequest {
    private DecisionType decisionType;
    private String raison;
}
