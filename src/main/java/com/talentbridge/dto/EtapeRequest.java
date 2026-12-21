package com.talentbridge.dto;


import com.talentbridge.enums.WorkflowStageType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EtapeRequest {
    private String nom;
    private WorkflowStageType stageType;
    private Integer ordre;
}
