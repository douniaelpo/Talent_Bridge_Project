
package com.talentbridge.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatistiqueEtapeDTO {

    private Long stageId;
    private String nomEtape;
    private int ordre;
    private long nombreCandidatures;
    private Double tauxPassage;
}
