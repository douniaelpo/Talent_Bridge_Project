package com.talentbridge.service;

import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.Interview;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.enums.InterviewStatut;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.exception.ObjectNotFound;
import com.talentbridge.exception.ParameterNotFound;
import com.talentbridge.exception.ActionNotAllowed;
import com.talentbridge.repository.AppartenanceRepository;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.AvailabilityRepository;
import com.talentbridge.repository.InterviewRepository;
import com.talentbridge.repository.UtilisateurRepository;
import com.talentbridge.repository.WorkflowStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final InterviewRepository interviewRepo;
    private final AvailabilityRepository availabilityRepo;
    private final ApplicationRepository appRepo;
    private final WorkflowStageRepository stageRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final AppartenanceRepository appartenanceRepo;





    @Transactional
    public Interview programmerInterview(Interview interview) {
        verifierHoraires(interview);


        Application application = appRepo.findByIdAndOrganisationId(
                        interview.getApplication().getId(), interview.getOrganisation().getId())
                .orElseThrow(() -> new ObjectNotFound("Candidature introuvable"));

        interview.setEvaluateur(chargerEvaluateur(interview.getEvaluateur().getId(), application.getOrganisation()));

        WorkflowStage stage = getStage(interview);
        verifierCandidatureEtEtape(application, stage);
        verifierDisponibiliteEtConflits(application, interview, null);

        interview.setApplication(application);
        interview.setWorkflowStage(stage);
        interview.setStatut(InterviewStatut.SCHEDULED);
        return interviewRepo.save(interview);
    }




    @Transactional
    public Interview modifierInterview(Long interviewId, Long organisationId, Interview nouvellesInformations) {
        Interview interview = getInterviewById(interviewId, organisationId);

        if (interview.getStatut() != InterviewStatut.SCHEDULED) {
            throw new ActionNotAllowed("Seuls les entretiens programmés peuvent être modifiés");
        }


        verifierHoraires(nouvellesInformations);

        Application application = interview.getApplication();

        nouvellesInformations.setEvaluateur(chargerEvaluateur(nouvellesInformations.getEvaluateur().getId(),
                application.getOrganisation()));

        WorkflowStage stage = getStage(nouvellesInformations);
        verifierCandidatureEtEtape(application, stage);

        verifierDisponibiliteEtConflits(application, nouvellesInformations, interviewId);

        interview.setWorkflowStage(stage);
        interview.setEvaluateur(nouvellesInformations.getEvaluateur());
        interview.setRecruteur(nouvellesInformations.getRecruteur());
        interview.setScheduledStart(nouvellesInformations.getScheduledStart());
        interview.setHoraireInterview(nouvellesInformations.getHoraireInterview());
        interview.setHoraireFin(nouvellesInformations.getHoraireFin());
        interview.setLocalisation(nouvellesInformations.getLocalisation());
        interview.setNotes(nouvellesInformations.getNotes());

        return interviewRepo.save(interview);
    }







    @Transactional
    public Interview annulerInterview(Long interviewId, Long organisationId) {
        return changerStatut(interviewId, organisationId, InterviewStatut.CANCELLED);
    }





    @Transactional
    public Interview terminerInterview(Long interviewId, Long organisationId) {
        return changerStatut(interviewId, organisationId, InterviewStatut.COMPLETED);
    }





    public Interview getInterviewById(Long interviewId, Long organisationId) {
        return interviewRepo.findByIdAndOrganisationId(interviewId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Entretien introuvable"));
    }




    public List<Interview> getInterviewsByApplicationId(Long applicationId, Long organisationId) {
        return interviewRepo.findByOrganisationIdAndApplication_Id(organisationId, applicationId);
    }



    public List<Interview> getAllInterviews(Long organisationId) {
        return interviewRepo.findByOrganisationId(organisationId);
    }





    private Interview changerStatut(Long interviewId, Long organisationId, InterviewStatut nouveauStatut) {
        Interview interview = getInterviewById(interviewId, organisationId);
        if (interview.getStatut() != InterviewStatut.SCHEDULED) {
            throw new ActionNotAllowed("Seuls les entretiens programmés peuvent être annulés ou terminés");
        }
        interview.setStatut(nouveauStatut);
        return interviewRepo.save(interview);
    }





    private void verifierHoraires(Interview interview) {
        if (interview.getEvaluateur() == null || interview.getEvaluateur().getId() == null) {
            throw new ParameterNotFound("L'évaluateur est obligatoire");
        }
        if (interview.getScheduledStart() == null || interview.getHoraireInterview() == null
                || interview.getHoraireFin() == null) {
            throw new ParameterNotFound("La date et les horaires de l'entretien sont obligatoires");
        }
        if (!interview.getHoraireFin().isAfter(interview.getHoraireInterview())) {
            throw new ParameterNotFound("L'heure de fin doit être après l'heure de début");
        }
    }






    private Utilisateur chargerEvaluateur(Long evaluateurId, Organisation organisation) {
        Utilisateur evaluateur = utilisateurRepo.findById(evaluateurId)
                .orElseThrow(() -> new ObjectNotFound("Evaluateur introuvable"));

        if (appartenanceRepo.findByUtilisateurAndOrganisationAndActiveTrue(evaluateur, organisation).isEmpty()) {
            throw new ObjectNotFound("Evaluateur introuvable");
        }
        return evaluateur;
    }






    private WorkflowStage getStage(Interview interview) {
        if (interview.getWorkflowStage() == null || interview.getWorkflowStage().getId() == null) {
            throw new ParameterNotFound("L'étape du workflow est obligatoire");
        }
        return stageRepo.findById(interview.getWorkflowStage().getId())
                .orElseThrow(() -> new ObjectNotFound("Étape du workflow introuvable"));
    }






    private void verifierCandidatureEtEtape(Application application, WorkflowStage stage) {
        if (application.getStatut() != ApplicationStatut.EN_ATTENTE) {
            throw new ActionNotAllowed("Cette candidature est déjà clôturée");
        }
        if (stage.getStageType() != WorkflowStageType.ENTRETIEN) {
            throw new ActionNotAllowed("L'entretien doit être associé à une étape de type ENTRETIEN");
        }
        if (!application.getCurrentStage().getId().equals(stage.getId())) {
            throw new ActionNotAllowed("L'entretien doit être associé à l'étape actuelle de la candidature");
        }
    }





    private void verifierDisponibiliteEtConflits(Application application, Interview interview, Long interviewId) {
        Long organisationId = application.getOrganisation().getId();
        Long evaluateurId = interview.getEvaluateur().getId();
        Long candidatId = application.getCandidat().getId();
        Long candidatUtilisateurId = application.getCandidat().getUtilisateur().getId();


        availabilityRepo.verrouillerDisponibilites(organisationId, evaluateurId, AvailabilityOwnerType.EVALUATEUR);
        availabilityRepo.verrouillerDisponibilites(organisationId, candidatUtilisateurId, AvailabilityOwnerType.CANDIDAT);

        LocalDateTime debut = LocalDateTime.of(interview.getScheduledStart(), interview.getHoraireInterview());
        LocalDateTime fin = LocalDateTime.of(interview.getScheduledStart(), interview.getHoraireFin());
        if (!availabilityRepo.estDisponible(organisationId, candidatUtilisateurId, AvailabilityOwnerType.CANDIDAT, debut, fin)) {
            throw new ActionNotAllowed("Le candidat n'est pas disponible pour cette période");
        }
        if (!availabilityRepo.estDisponible(organisationId, evaluateurId, AvailabilityOwnerType.EVALUATEUR, debut, fin)) {
            throw new ActionNotAllowed("L'évaluateur n'est pas disponible pour cette période");
        }


        if (interviewRepo.existeConflitEvaluateur(organisationId, evaluateurId, interview.getScheduledStart(),
                InterviewStatut.SCHEDULED, interview.getHoraireInterview(), interview.getHoraireFin(), interviewId)) {
            throw new ActionNotAllowed("L'évaluateur possède déjà un entretien à cette période");
        }

        if (interviewRepo.existeConflitCandidat(organisationId, candidatId, interview.getScheduledStart(),
                InterviewStatut.SCHEDULED, interview.getHoraireInterview(), interview.getHoraireFin(), interviewId)) {
            throw new ActionNotAllowed("Le candidat possède déjà un entretien à cette période");


        }
    }






    public List<Utilisateur> getEvaluateurs(Organisation organisation) {

        List<Utilisateur> evaluateurs = new ArrayList<>();

        for (Appartenance appartenance : appartenanceRepo.findByOrganisation(organisation)) {
            if (appartenance.isActive() && appartenance.getRole().getNomRole().equals("EVALUATOR")) {
                evaluateurs.add(appartenance.getUtilisateur());
            }
        }
        return evaluateurs;
    }
}
