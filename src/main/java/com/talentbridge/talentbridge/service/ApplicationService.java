
package com.talentbridge.talentbridge.service;

import com.talentbridge.talentbridge.entity.Application;
import com.talentbridge.talentbridge.entity.OrganisationWorkflow;
import com.talentbridge.talentbridge.entity.WorkflowStage;
import com.talentbridge.talentbridge.enums.ApplicationStatut;
import com.talentbridge.talentbridge.exception.ObjectNotFound;
import com.talentbridge.talentbridge.exception.ParameterNotFound;
import com.talentbridge.talentbridge.repository.ApplicationRepository;
import com.talentbridge.talentbridge.repository.OrganisationWorkflowRepository;
import com.talentbridge.talentbridge.repository.WorkflowStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository appRepo;
    private final OrganisationWorkflowRepository workflowRepo;
    private final WorkflowStageRepository stageRepo;
    private final ApplicationWorkflowHistoriqueService historiqueService;

    @Transactional
    public Application createApplication(Application application) {

        if (application == null) {
            throw new ParameterNotFound("L'application est obligatoire");
        }

        if (application.getOrganisationId() == null || application.getOrganisationId() <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est obligatoire");
        }

        if (application.getCandidatId() == null || application.getCandidatId() <= 0) {
            throw new ParameterNotFound("L'id du candidat est obligatoire");
        }

        if (application.getOffreVersionId() == null || application.getOffreVersionId() <= 0) {
            throw new ParameterNotFound("L'id de la version de l'offre est obligatoire");
        }

        if (application.getWorkflow() == null || application.getWorkflow().getId() == null) {
            throw new ParameterNotFound("Le workflow de recrutement est obligatoire");
        }

        OrganisationWorkflow workflow = workflowRepo.findByIdAndOrganisationId(
                application.getWorkflow().getId(), application.getOrganisationId()
        ).orElseThrow(() -> new ObjectNotFound("Workflow introuvable pour cette organisation"));

        WorkflowStage firstStage = stageRepo.findFirstByWorkflow_IdOrderByOrdreAsc(workflow.getId())
                .orElseThrow(() -> new ObjectNotFound("Le workflow ne contient aucune étape"));

        application.setWorkflow(workflow);
        application.setCurrentStage(firstStage);
        application.setStatut(ApplicationStatut.EN_ATTENTE);

        if (application.getApplicationDate() == null) {
            application.setApplicationDate(LocalDateTime.now());
        }

        Application savedApplication = appRepo.save(application);

        historiqueService.enregistrerChangementEtape(savedApplication, null,
                firstStage, null, "Création de la candidature");

        return savedApplication;
    }






    public List<Application> getAllApplications(Long organisationId) {

        verifierOrganisationId(organisationId);

        return appRepo.findByOrganisationId(organisationId);
    }





    public Application getApplicationById(Long id, Long organisationId) {

        verifierIdentifiants(id, organisationId);

        return appRepo.findByIdAndOrganisationId(id, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Candidature introuvable"));
    }







    public long countApplicationsPerOrganisation(Long organisationId) {

        verifierOrganisationId(organisationId);

        return appRepo.countByOrganisationId(organisationId);
    }







    @Transactional
    public Application updateApplication(Long id, Long organisationId, Application updatedApplication) {

        verifierIdentifiants(id, organisationId);

        if (updatedApplication == null) {
            throw new ParameterNotFound("Les nouvelles informations sont obligatoires");
        }

        Application existingApplication = getApplicationById(id, organisationId);

        existingApplication.setSource(updatedApplication.getSource());

        return appRepo.save(existingApplication);
    }







    public List<Application> getApplicationsByCandidatId(Long organisationId, Long candidatId) {

        verifierOrganisationId(organisationId);

        if (candidatId == null || candidatId <= 0) {
            throw new ParameterNotFound("L'id du candidat est invalide");
        }

        return appRepo.findByOrganisationIdAndCandidatId(organisationId, candidatId);
    }






    public List<Application> getApplicationsByStatut(Long organisationId, ApplicationStatut statut) {

        verifierOrganisationId(organisationId);

        if (statut == null) {
            throw new ParameterNotFound("Le statut est obligatoire");
        }

        return appRepo.findByOrganisationIdAndStatut(organisationId, statut);
    }






    public long countApplicationsByStatut(Long organisationId, ApplicationStatut statut) {

        verifierOrganisationId(organisationId);

        if (statut == null) {
            throw new ParameterNotFound("Le statut est obligatoire");
        }

        return appRepo.countByOrganisationIdAndStatut(organisationId, statut);
    }





    public boolean applicationExists(Long id, Long organisationId) {

        verifierIdentifiants(id, organisationId);

        return appRepo.existsByIdAndOrganisationId(id, organisationId);
    }






    private void verifierOrganisationId(Long organisationId) {
        if (organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est invalide");
        }
    }






    private void verifierIdentifiants(Long id, Long organisationId) {
        if (id == null || id <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les identifiants sont invalides");
        }
    }
}
