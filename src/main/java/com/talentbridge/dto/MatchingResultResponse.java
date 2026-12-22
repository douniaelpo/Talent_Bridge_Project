package com.talentbridge.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchingResultResponse {

    private Long id;

    private Long candidateId;

    private Long offerVersionId;

    private Long criteriaVersionId;

    private Double totalScore;

    private Boolean missingMandatorySkills;

    private List<String> breakdown;

    private String candidateSnapshot;

    private LocalDateTime calculatedAt;

    private String candidateName;

}
