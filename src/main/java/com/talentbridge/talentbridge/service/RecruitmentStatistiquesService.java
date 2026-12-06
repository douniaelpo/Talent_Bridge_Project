
package com.talentbridge.talentbridge.service;

import com.talentbridge.talentbridge.dto.RecruitmentStatistiquesDTO;
import com.talentbridge.talentbridge.dto.StatistiqueEtapeDTO;
import com.talentbridge.talentbridge.entity.Application;
import com.talentbridge.talentbridge.entity.Decision;
import com.talentbridge.talentbridge.enums.ApplicationStatut;
import com.talentbridge.talentbridge.exception.ParameterNotFound;
import com.talentbridge.talentbridge.repository.ApplicationRepository;
import com.talentbridge.talentbridge.repository.ApplicationWorkflowHistoriqueRepository;
import com.talentbridge.talentbridge.repository.DecisionRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecruitmentStatistiquesService {

    private final ApplicationRepository appRepo;
    private final DecisionRepository decisionRepo;
    private final ApplicationWorkflowHistoriqueRepository historiqueRepo;

    public RecruitmentStatistiquesService(ApplicationRepository appRepo, DecisionRepository decisionRepo,
                                          ApplicationWorkflowHistoriqueRepository historiqueRepo) {
        this.appRepo = appRepo;
        this.decisionRepo = decisionRepo;
        this.historiqueRepo = historiqueRepo;
    }

    public RecruitmentStatistiquesDTO getStatistiques(Long organisationId) {

        if (organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("ID organisation invalide");
        }

        long total = appRepo.countByOrganisationId(organisationId);
        long enAttente = appRepo.countByOrganisationIdAndStatut(organisationId, ApplicationStatut.EN_ATTENTE);
        long acceptees = appRepo.countByOrganisationIdAndStatut(organisationId, ApplicationStatut.ACCEPTE);
        long rejetees = appRepo.countByOrganisationIdAndStatut(organisationId, ApplicationStatut.REJETE);

        long totalDecisions = acceptees + rejetees;
        double tauxAcceptation = totalDecisions == 0 ? 0 : (double) acceptees / totalDecisions * 100;

        List<Decision> decisions = decisionRepo.findByOrganisationId(organisationId);
        double dureeMoyenne = calculerDureeMoyenne(decisions);

        List<Application> applications = appRepo.findByOrganisationId(organisationId);
        Map<String, Long> repartitionParSource = new HashMap<>();

        for (Application application : applications) {
            String source = application.getSource() == null || application.getSource().isBlank()
                    ? "Non renseignée" : application.getSource();

            repartitionParSource.merge(source, 1L, Long::sum);
        }

        List<Object[]> resultatsEtapes = historiqueRepo.statistiquesParEtape(organisationId);
        List<StatistiqueEtapeDTO> statistiquesParEtape = resultatsEtapes.stream()
                .map(ligne -> new StatistiqueEtapeDTO(
                        ((Number) ligne[0]).longValue(),
                        (String) ligne[1],
                        ((Number) ligne[2]).intValue(),
                        ((Number) ligne[3]).longValue()
                ))
                .toList();

        return new RecruitmentStatistiquesDTO(total, enAttente, acceptees, rejetees,
                tauxAcceptation, dureeMoyenne, repartitionParSource, statistiquesParEtape);
    }

    private double calculerDureeMoyenne(List<Decision> decisions) {

        if (decisions.isEmpty()) {
            return 0;
        }

        long totalMinutes = 0;
        int nombreDecisions = 0;

        for (Decision decision : decisions) {
            if (decision.getApplication() != null && decision.getApplication().getApplicationDate() != null
                    && decision.getDecisionDate() != null) {

                long minutes = Duration.between(
                        decision.getApplication().getApplicationDate(),
                        decision.getDecisionDate()
                ).toMinutes();

                if (minutes >= 0) {
                    totalMinutes += minutes;
                    nombreDecisions++;
                }
            }
        }

        return nombreDecisions == 0 ? 0 : (double) totalMinutes / nombreDecisions / 1440;
    }
}
