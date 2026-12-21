package com.talentbridge.service;

import com.talentbridge.entity.Application;
import com.talentbridge.entity.Decision;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.DecisionType;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.exception.ObjectNotFound;
import com.talentbridge.exception.ParameterNotFound;
import com.talentbridge.exception.ActionNotAllowed;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.DecisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DecisionService {

    private final DecisionRepository decisionRepo;
    private final ApplicationRepository appRepo;
    private final ApplicationWorkflowHistoriqueService historiqueService;

    @Transactional
    public Decision prendreDecision(Long applicationId, Long organisationId, Utilisateur decidedBy,
                                    DecisionType decisionType, String raison) {

        if (decisionType == null) {
            throw new ParameterNotFound("Le type de décision est obligatoire");
        }
        if (raison == null || raison.isBlank()) {
            throw new ParameterNotFound("La raison de la décision est obligatoire");
        }


        Application application = appRepo.findByIdAndOrganisationId(applicationId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Candidature introuvable"));

        if (application.getStatut() != ApplicationStatut.EN_ATTENTE
                || decisionRepo.existsByApplication_Id(applicationId)) {
            throw new ActionNotAllowed("Une décision a déjà été prise pour cette candidature");
        }

        if (decisionType == DecisionType.ACCEPTED) {

             if (application.getCurrentStage().getStageType() != WorkflowStageType.DECISION_FINALE) {
                throw new ActionNotAllowed("L'acceptation est autorisée uniquement à l'étape de décision finale");
            }
            application.setStatut(ApplicationStatut.ACCEPTE);
        } else {

            application.setStatut(ApplicationStatut.REJETE);
        }
        appRepo.save(application);

        Decision decision = new Decision();
        decision.setOrganisation(application.getOrganisation());
        decision.setApplication(application);
        decision.setDecidedBy(decidedBy);
        decision.setDecisionType(decisionType);
        decision.setRaison(raison);
        decision.setDecisionDate(LocalDateTime.now());
        Decision saved = decisionRepo.save(decision);



        historiqueService.enregistrerDecision(application, decidedBy, raison);

        return saved;
    }
}
