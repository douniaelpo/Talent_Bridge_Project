
package com.talentbridge.talentbridge.service;

import com.talentbridge.talentbridge.entity.Application;
import com.talentbridge.talentbridge.entity.Decision;
import com.talentbridge.talentbridge.enums.ApplicationStatut;
import com.talentbridge.talentbridge.enums.DecisionType;
import com.talentbridge.talentbridge.enums.WorkflowStageType;
import com.talentbridge.talentbridge.exception.ObjectNotFound;
import com.talentbridge.talentbridge.exception.ParameterNotFound;
import com.talentbridge.talentbridge.exception.TransitionNotAllowed;
import com.talentbridge.talentbridge.repository.ApplicationRepository;
import com.talentbridge.talentbridge.repository.DecisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DecisionService {

    private final DecisionRepository decisionRepo;
    private final ApplicationRepository appRepo;

    @Transactional
    public Decision prendreDecision(Long applicationId, Long organisationId, Long decidedBy,
                                    DecisionType decisionType, String raison) {

        if (applicationId == null || applicationId <= 0) {
            throw new ParameterNotFound("L'id de la candidature est invalide");
        }

        if (organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est invalide");
        }

        if (decidedBy == null || decidedBy <= 0) {
            throw new ParameterNotFound("L'id du décideur est invalide");
        }

        if (decisionType == null) {
            throw new ParameterNotFound("Le type de décision est obligatoire");
        }

        if (raison == null || raison.isBlank()) {
            throw new ParameterNotFound("La raison de la décision est obligatoire");
        }

        Application application = appRepo.findById(applicationId)
                .orElseThrow(() -> new ObjectNotFound("Candidature introuvable avec l'id : " + applicationId));

        if (application.getOrganisationId() == null ||
                !application.getOrganisationId().equals(organisationId)) {
            throw new TransitionNotAllowed("Cette candidature n'appartient pas à cette organisation");
        }

        if (application.getStatut() != ApplicationStatut.EN_ATTENTE) {
            throw new TransitionNotAllowed("Cette candidature possède déjà un statut final");
        }

        if (decisionRepo.existsByApplication_Id(applicationId)) {
            throw new TransitionNotAllowed("Une décision existe déjà pour cette candidature");
        }

        if (decisionType == DecisionType.ACCEPTED) {

            if (application.getCurrentStage() == null ||
                    application.getCurrentStage().getStageType() != WorkflowStageType.DECISION_FINALE) {
                throw new TransitionNotAllowed("L'acceptation est autorisée uniquement à l'étape de décision finale");
            }

            application.setStatut(ApplicationStatut.ACCEPTE);

        } else if (decisionType == DecisionType.REJECTED) {

            application.setStatut(ApplicationStatut.REJETE);
        }

        Decision decision = new Decision();
        decision.setOrganisationId(organisationId);
        decision.setApplication(application);
        decision.setDecidedBy(decidedBy);
        decision.setDecisionType(decisionType);
        decision.setRaison(raison);
        decision.setDecisionDate(LocalDateTime.now());

        appRepo.save(application);

        return decisionRepo.save(decision);
    }
}
