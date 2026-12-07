package com.talentbridge.dto;


import com.talentbridge.enums.Recommendation;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EvaluationRequest {
    private Long applicationId;
    private Long workflowStageId;
    private Long evaluateurId;
    private Double scoreTechnique;
    private Recommendation recommendation;
    private String strengths;
    private String weaknesses;
    private String comments;
}
