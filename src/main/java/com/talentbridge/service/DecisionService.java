package com.talentbridge.service;

import com.talentbridge.entity.Application;
import com.talentbridge.entity.Decision;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.DecisionType;
import com.talentbridge.enums.InterviewStatut;
import com.talentbridge.enums.RoleType;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.DecisionRepository;
import com.talentbridge.repository.EvaluationRepository;
import com.talentbridge.repository.InterviewRepository;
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
    private final InterviewRepository interviewRepo;
    private final EvaluationRepository evaluationRepo;

    @Transactional
    public Decision prendreDecision(Long applicationId, Long organisationId, Utilisateur decidedBy, RoleType role,
                                    DecisionType decisionType, String raison) {

        if (decisionType == null) {
            throw new BusinessRuleException("Le type de décision est obligatoire");
        }
        if (raison == null || raison.isBlank()) {
            throw new BusinessRuleException("La raison de la décision est obligatoire");
        }


        Application application = appRepo.findByIdAndOrganisationId(applicationId, organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable"));

        if (application.getStatut() != ApplicationStatut.EN_ATTENTE
                || decisionRepo.existsByApplication_Id(applicationId)) {
            throw new BusinessRuleException("Une décision a déjà été prise pour cette candidature");
        }

        if (decisionType == DecisionType.ACCEPTED) {

            if (role != RoleType.COMPANY_MANAGER) {
                throw new BusinessRuleException("Seul le responsable d'entreprise peut accepter une candidature");
            }

             if (application.getCurrentStage().getStageType() != WorkflowStageType.DECISION_FINALE) {
                throw new BusinessRuleException("L'acceptation est autorisée uniquement à l'étape de décision finale");
            }
            if (!interviewRepo.existsByApplication_IdAndStatut(applicationId, InterviewStatut.COMPLETED)) {
                throw new BusinessRuleException("Impossible d'accepter sans entretien termine");
            }
            if (!evaluationRepo.existsByApplication_Id(applicationId)) {
                throw new BusinessRuleException("Impossible d'accepter sans evaluation technique");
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






    public Decision getDecision(Long applicationId, Long organisationId) {
        return decisionRepo.findByApplication_IdAndOrganisationId(applicationId, organisationId).orElse(null);
    }
}
