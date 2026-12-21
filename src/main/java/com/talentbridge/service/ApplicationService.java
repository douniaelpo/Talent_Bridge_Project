
package com.talentbridge.service;

import com.talentbridge.entity.Application;
import com.talentbridge.entity.CandidateProfile;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.entity.OrganisationWorkflow;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.OfferStatus;
import com.talentbridge.exception.ActionNotAllowed;
import com.talentbridge.exception.ObjectNotFound;
import com.talentbridge.exception.ParameterNotFound;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.CandidateProfileRepository;
import com.talentbridge.repository.JobOfferVersionRepository;
import com.talentbridge.repository.OrganisationWorkflowRepository;
import com.talentbridge.repository.WorkflowStageRepository;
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
    private final JobOfferVersionRepository offreVersionRepo;
    private final CandidateProfileRepository candidateProfileRepo;

    @Transactional
    public Application createApplication(Utilisateur utilisateur, Long offreVersionId, String source) {

        if (offreVersionId == null || offreVersionId <= 0) {
            throw new ParameterNotFound("L'id de la version de l'offre est obligatoire");
        }

        CandidateProfile candidat = getProfilCandidat(utilisateur);

        JobOfferVersion offreVersion = offreVersionRepo.findById(offreVersionId)
                .orElseThrow(() -> new ObjectNotFound("Offre introuvable"));

        Long organisationId = offreVersion.getOffer().getOrganizationId();

        if (!organisationId.equals(candidat.getOrganisation().getId())) {
            throw new ObjectNotFound("Offre introuvable");
        }

        if (offreVersion.getOffer().getStatus() != OfferStatus.PUBLISHED) {
            throw new ActionNotAllowed("Cette offre n'est pas publiee");
        }

        if (appRepo.existsByCandidat_IdAndOffreVersion_Offer_Id(candidat.getId(), offreVersion.getOffer().getId())) {
            throw new ActionNotAllowed("Vous avez deja postule a cette offre");
        }

        OrganisationWorkflow workflow = workflowRepo.findByOrganisationIdAndActiveTrue(organisationId)
                .orElseThrow(() -> new ActionNotAllowed("Aucun processus de recrutement actif pour cette organisation"));

        WorkflowStage firstStage = stageRepo.findFirstByWorkflow_IdOrderByOrdreAsc(workflow.getId())
                .orElseThrow(() -> new ObjectNotFound("Le workflow ne contient aucune étape"));

        Application application = new Application();
        application.setOrganisation(candidat.getOrganisation());
        application.setCandidat(candidat);
        application.setOffreVersion(offreVersion);
        application.setSource(source);
        application.setWorkflow(workflow);
        application.setCurrentStage(firstStage);
        application.setStatut(ApplicationStatut.EN_ATTENTE);
        application.setApplicationDate(LocalDateTime.now());

        Application savedApplication = appRepo.save(application);

        historiqueService.enregistrerChangementEtape(savedApplication, null,
                firstStage, utilisateur, "Creation de la candidature");

        return savedApplication;
    }






    public List<Application> getMesCandidatures(Utilisateur utilisateur) {

        CandidateProfile candidat = getProfilCandidat(utilisateur);

        return appRepo.findByCandidatId(candidat.getId());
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






    private CandidateProfile getProfilCandidat(Utilisateur utilisateur) {
        return candidateProfileRepo.findByUtilisateur(utilisateur)
                .orElseThrow(() -> new ObjectNotFound("Profil candidat introuvable"));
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
