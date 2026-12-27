package com.talentbridge.service;

import com.talentbridge.dto.RecruitmentStatistiquesDTO;
import com.talentbridge.dto.StatistiqueEtapeDTO;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.Decision;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.ApplicationWorkflowHistoriqueRepository;
import com.talentbridge.repository.DecisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RecruitmentStatistiquesService {

    private final ApplicationRepository appRepo;
    private final DecisionRepository decisionRepo;
    private final ApplicationWorkflowHistoriqueRepository historiqueRepo;

    public RecruitmentStatistiquesDTO getStatistiques(Long organisationId) {

        long total     = appRepo.countByOrganisationId(organisationId);
        long enAttente = appRepo.countByOrganisationIdAndStatut(organisationId, ApplicationStatut.EN_ATTENTE);
        long acceptees = appRepo.countByOrganisationIdAndStatut(organisationId, ApplicationStatut.ACCEPTE);
        long rejetees  = appRepo.countByOrganisationIdAndStatut(organisationId, ApplicationStatut.REJETE);

        double tauxAcceptation = 0;
        if (acceptees + rejetees > 0) {
            tauxAcceptation = (double) acceptees / (acceptees + rejetees) * 100;
        }

        double dureeMoyenne = calculerDureeMoyenne(decisionRepo.findByOrganisationId(organisationId));

        Map<String, Long> repartitionParSource = new HashMap<>();
        for (Application application : appRepo.findByOrganisationId(organisationId)) {
            String source = application.getSource();
            if (source == null || source.isBlank()) {
                source = "Non renseignée";
            }
            if (repartitionParSource.containsKey(source)) {
                repartitionParSource.put(source, repartitionParSource.get(source) + 1);
            } else {
                repartitionParSource.put(source, 1L);
            }
        }

        List<StatistiqueEtapeDTO> statistiquesParEtape = new ArrayList<>();
        for (Object[] ligne : historiqueRepo.statistiquesParEtape(organisationId)) {
            Long stageId = ((Number) ligne[0]).longValue();
            String nom   = (String) ligne[1];
            int ordre    = ((Number) ligne[2]).intValue();
            long nombre  = ((Number) ligne[3]).longValue();
            statistiquesParEtape.add(new StatistiqueEtapeDTO(stageId, nom, ordre, nombre, null));
        }

        for (int i = 0; i < statistiquesParEtape.size() - 1; i++) {
            StatistiqueEtapeDTO etape = statistiquesParEtape.get(i);
            StatistiqueEtapeDTO suivante = statistiquesParEtape.get(i + 1);
            if (etape.getNombreCandidatures() > 0) {
                etape.setTauxPassage((double) suivante.getNombreCandidatures() / etape.getNombreCandidatures() * 100);
            }
        }

        return new RecruitmentStatistiquesDTO(total, enAttente, acceptees, rejetees,
                tauxAcceptation, dureeMoyenne, repartitionParSource, statistiquesParEtape);
    }

    private double calculerDureeMoyenne(List<Decision> decisions) {
        long totalMinutes = 0;
        int nombre = 0;

        for (Decision decision : decisions) {
            long minutes = Duration.between(
                    decision.getApplication().getApplicationDate(),
                    decision.getDecisionDate()
            ).toMinutes();
            totalMinutes += minutes;
            nombre++;
        }

        if (nombre == 0) {
            return 0;
        }
        return (double) totalMinutes / nombre / 1440;
    }
}