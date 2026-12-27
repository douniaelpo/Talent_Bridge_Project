
package com.talentbridge.dto;

import com.talentbridge.dto.StatistiqueEtapeDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecruitmentStatistiquesDTO {

    private long totalCandidatures;
    private long candidaturesEnAttente;
    private long candidaturesAcceptees;
    private long candidaturesRejetees;

    private double tauxAcceptation;
    private double dureeMoyenneRecrutement;

    private Map<String, Long> repartitionParSource;
    private List<StatistiqueEtapeDTO> statistiquesParEtape;
}
