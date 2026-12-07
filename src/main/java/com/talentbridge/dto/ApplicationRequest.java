package com.talentbridge.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationRequest {
    private Long candidatId;
    private Long offreVersionId;
    private Long workflowId;
    private String source;
}
