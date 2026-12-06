package com.talentbridge.service;

import com.talentbridge.entity.Application;
import com.talentbridge.entity.ApplicationWorkflowHistorique;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.exception.ParameterNotFound;
import com.talentbridge.repository.ApplicationWorkflowHistoriqueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationWorkflowHistoriqueService {

    private final ApplicationWorkflowHistoriqueRepository historiqueRepo;



    @Transactional
    public ApplicationWorkflowHistorique enregistrerChangementEtape(Application application,
                                                                    WorkflowStage previousStage,
                                                                    WorkflowStage newStage,
                                                                    Long changedBy,
                                                                    String raison) {
        return enregistrer(application, previousStage, newStage, changedBy, raison);
    }


    @Transactional
    public ApplicationWorkflowHistorique enregistrerDecision(Application application,
                                                             Long decidedBy,
                                                             String raison) {
        return enregistrer(application, application.getCurrentStage(),
                application.getCurrentStage(), decidedBy, raison);
    }

    private ApplicationWorkflowHistorique enregistrer(Application application,
                                                      WorkflowStage previousStage,
                                                      WorkflowStage newStage,
                                                      Long changedBy,
                                                      String raison) {
        if (raison == null || raison.isBlank()) {
            throw new ParameterNotFound("La raison est obligatoire");
        }
        ApplicationWorkflowHistorique historique = new ApplicationWorkflowHistorique();
        historique.setOrganisationId(application.getOrganisationId());
        historique.setApplication(application);
        historique.setPreviousStage(previousStage);
        historique.setNewStage(newStage);
        historique.setStatut(application.getStatut());
        historique.setChangedBy(changedBy);
        historique.setRaison(raison);
        historique.setChangedDate(LocalDateTime.now());
        return historiqueRepo.save(historique);
    }

    public List<ApplicationWorkflowHistorique> getHistoriqueByApplicationId(Long applicationId, Long organisationId) {
        return historiqueRepo.findByApplication_IdAndOrganisationId(applicationId, organisationId);
    }

    public List<ApplicationWorkflowHistorique> getAllHistorique(Long organisationId) {
        return historiqueRepo.findByOrganisationId(organisationId);
    }

    public long countHistoriqueByApplicationId(Long applicationId, Long organisationId) {
        return historiqueRepo.countByApplication_IdAndOrganisationId(applicationId, organisationId);
    }
}
