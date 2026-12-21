package com.talentbridge.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class InterviewRequest {
    private Long applicationId;
    private Long workflowStageId;
    private Long evaluateurId;
    private Long recruteurId;
    private LocalDate date;
    private LocalTime horaireInterview;
    private LocalTime horaireFin;
    private String localisation;
    private String notes;
}
