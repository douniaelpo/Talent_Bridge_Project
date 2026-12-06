
package com.talentbridge.talentbridge.service;

import com.talentbridge.talentbridge.entity.Application;
import com.talentbridge.talentbridge.entity.ApplicationWorkflowHistorique;
import com.talentbridge.talentbridge.entity.WorkflowStage;
import com.talentbridge.talentbridge.exception.ParameterNotFound;
import com.talentbridge.talentbridge.exception.TransitionNotAllowed;
import com.talentbridge.talentbridge.repository.ApplicationWorkflowHistoriqueRepository;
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
    public ApplicationWorkflowHistorique enregistrerChangementEtape(
            Application application,
            WorkflowStage previousStage,
            WorkflowStage newStage,
            Long changedBy,
            String raison) {

        if (application == null) {
            throw new ParameterNotFound("L'application est obligatoire");
        }

        if (application.getOrganisationId() == null || application.getOrganisationId() <= 0) {
            throw new ParameterNotFound("L'organisation est obligatoire");
        }

        if (application.getWorkflow() == null || application.getWorkflow().getId() == null) {
            throw new ParameterNotFound("Le workflow de l'application est obligatoire");
        }

        if (application.getWorkflow().getOrganisationId() == null ||
                !application.getOrganisationId().equals(application.getWorkflow().getOrganisationId())) {
            throw new TransitionNotAllowed("Le workflow n'appartient pas à cette organisation");
        }

        if (newStage == null || newStage.getId() == null) {
            throw new ParameterNotFound("La nouvelle étape est obligatoire");
        }

        if (newStage.getWorkflow() == null || newStage.getWorkflow().getId() == null ||
                !application.getWorkflow().getId().equals(newStage.getWorkflow().getId())) {
            throw new TransitionNotAllowed("La nouvelle étape n'appartient pas au workflow de l'application");
        }

        if (previousStage != null) {

            if (previousStage.getId() == null) {
                throw new ParameterNotFound("L'ancienne étape est invalide");
            }

            if (previousStage.getWorkflow() == null || previousStage.getWorkflow().getId() == null ||
                    !application.getWorkflow().getId().equals(previousStage.getWorkflow().getId())) {
                throw new TransitionNotAllowed("L'ancienne étape n'appartient pas au workflow de l'application");
            }

            if (previousStage.getId().equals(newStage.getId())) {
                throw new TransitionNotAllowed("L'ancienne et la nouvelle étape doivent être différentes");
            }
        }

        if (changedBy != null && changedBy <= 0) {
            throw new ParameterNotFound("L'id de l'utilisateur est invalide");
        }

        if (raison == null || raison.isBlank()) {
            throw new ParameterNotFound("La raison du changement d'étape est obligatoire");
        }

        ApplicationWorkflowHistorique historique = new ApplicationWorkflowHistorique();

        historique.setOrganisationId(application.getOrganisationId());
        historique.setApplication(application);
        historique.setPreviousStage(previousStage);
        historique.setNewStage(newStage);
        historique.setChangedBy(changedBy);
        historique.setRaison(raison);
        historique.setChangedDate(LocalDateTime.now());

        return historiqueRepo.save(historique);
    }








    public List<ApplicationWorkflowHistorique> getHistoriqueByApplicationId(Long applicationId, Long organisationId) {

        verifierIdentifiants(applicationId, organisationId);

        return historiqueRepo.findByApplication_IdAndOrganisationId(applicationId, organisationId);
    }






    public List<ApplicationWorkflowHistorique> getAllHistorique(Long organisationId) {

        if (organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est invalide");
        }

        return historiqueRepo.findByOrganisationId(organisationId);
    }





    public long countHistoriqueByApplicationId(Long applicationId, Long organisationId) {

        verifierIdentifiants(applicationId, organisationId);

        return historiqueRepo.countByApplication_IdAndOrganisationId(applicationId, organisationId);
    }






    private void verifierIdentifiants(Long applicationId, Long organisationId) {
        if (applicationId == null || applicationId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les identifiants sont invalides");
        }
    }
}
