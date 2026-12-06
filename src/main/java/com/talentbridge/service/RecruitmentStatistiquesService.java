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

        // Nombre de candidatures par statut
        long total     = appRepo.countByOrganisationId(organisationId);
        long enAttente = appRepo.countByOrganisationIdAndStatut(organisationId, ApplicationStatut.EN_ATTENTE);
        long acceptees = appRepo.countByOrganisationIdAndStatut(organisationId, ApplicationStatut.ACCEPTE);
        long rejetees  = appRepo.countByOrganisationIdAndStatut(organisationId, ApplicationStatut.REJETE);

        // Taux d'acceptation (en %) parmi les candidatures décidées
        double tauxAcceptation = 0;
        if (acceptees + rejetees > 0) {
            tauxAcceptation = (double) acceptees / (acceptees + rejetees) * 100;
        }

        // Duree moyenne de recrutement (en jours)
        double dureeMoyenne = calculerDureeMoyenne(decisionRepo.findByOrganisationId(organisationId));

        // Nombre de candidatures par source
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

        //  Nombre de candidatures ayant atteint chaque etape
        //   Chaque ligne = [id de l'étape, nom, ordre, nombre de candidatures]
        List<StatistiqueEtapeDTO> statistiquesParEtape = new ArrayList<>();
        for (Object[] ligne : historiqueRepo.statistiquesParEtape(organisationId)) {
            Long stageId = ((Number) ligne[0]).longValue();
            String nom   = (String) ligne[1];
            int ordre    = ((Number) ligne[2]).intValue();
            long nombre  = ((Number) ligne[3]).longValue();
            statistiquesParEtape.add(new StatistiqueEtapeDTO(stageId, nom, ordre, nombre));
        }

        return new RecruitmentStatistiquesDTO(total, enAttente, acceptees, rejetees,
                tauxAcceptation, dureeMoyenne, repartitionParSource, statistiquesParEtape);
    }

    // Moyenne, en jours, entre la date de candidature et la date de decision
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
        return (double) totalMinutes / nombre / 1440;   // 1440 minutes = 1 jour
    }
}