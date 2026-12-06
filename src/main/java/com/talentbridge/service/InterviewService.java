package com.talentbridge.service;

import com.talentbridge.entity.Application;
import com.talentbridge.entity.Interview;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.enums.InterviewStatut;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.exception.ObjectNotFound;
import com.talentbridge.exception.ParameterNotFound;
import com.talentbridge.exception.TransitionNotAllowed;
import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.AvailabilityRepository;
import com.talentbridge.repository.InterviewRepository;
import com.talentbridge.repository.WorkflowStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final InterviewRepository interviewRepo;
    private final AvailabilityRepository availabilityRepo;
    private final ApplicationRepository appRepo;
    private final WorkflowStageRepository stageRepo;

    @Transactional
    public Interview programmerInterview(Interview interview) {
        verifierHoraires(interview);


        Application application = appRepo.findByIdAndOrganisationId(
                        interview.getApplication().getId(), interview.getOrganisationId())
                .orElseThrow(() -> new ObjectNotFound("Candidature introuvable"));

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
            throw new TransitionNotAllowed("Seuls les entretiens programmés peuvent être modifiés");
        }
        verifierHoraires(nouvellesInformations);


        nouvellesInformations.setOrganisationId(organisationId);
        Application application = interview.getApplication();

        WorkflowStage stage = getStage(nouvellesInformations);
        verifierCandidatureEtEtape(application, stage);

        verifierDisponibiliteEtConflits(application, nouvellesInformations, interviewId);

        interview.setWorkflowStage(stage);
        interview.setEvaluateurId(nouvellesInformations.getEvaluateurId());
        interview.setRecruteurId(nouvellesInformations.getRecruteurId());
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
            throw new TransitionNotAllowed("Seuls les entretiens programmés peuvent être annulés ou terminés");
        }
        interview.setStatut(nouveauStatut);
        return interviewRepo.save(interview);
    }



    private void verifierHoraires(Interview interview) {
        if (interview.getEvaluateurId() == null) {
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



    private WorkflowStage getStage(Interview interview) {
        if (interview.getWorkflowStage() == null || interview.getWorkflowStage().getId() == null) {
            throw new ParameterNotFound("L'étape du workflow est obligatoire");
        }
        return stageRepo.findById(interview.getWorkflowStage().getId())
                .orElseThrow(() -> new ObjectNotFound("Étape du workflow introuvable"));
    }


    private void verifierCandidatureEtEtape(Application application, WorkflowStage stage) {
        if (application.getStatut() != ApplicationStatut.EN_ATTENTE) {
            throw new TransitionNotAllowed("Cette candidature est déjà clôturée");
        }
        if (stage.getStageType() != WorkflowStageType.ENTRETIEN) {
            throw new TransitionNotAllowed("L'entretien doit être associé à une étape de type ENTRETIEN");
        }
        if (!application.getCurrentStage().getId().equals(stage.getId())) {
            throw new TransitionNotAllowed("L'entretien doit être associé à l'étape actuelle de la candidature");
        }
    }

    private void verifierDisponibiliteEtConflits(Application application, Interview interview, Long interviewId) {
        Long organisationId = interview.getOrganisationId();
        Long evaluateurId = interview.getEvaluateurId();
        Long candidatId = application.getCandidatId();



        availabilityRepo.verrouillerDisponibilites(organisationId, evaluateurId, AvailabilityOwnerType.EVALUATEUR);
        availabilityRepo.verrouillerDisponibilites(organisationId, candidatId, AvailabilityOwnerType.CANDIDAT);


        LocalDateTime debut = LocalDateTime.of(interview.getScheduledStart(), interview.getHoraireInterview());
        LocalDateTime fin = LocalDateTime.of(interview.getScheduledStart(), interview.getHoraireFin());
        if (!availabilityRepo.estDisponible(organisationId, candidatId, AvailabilityOwnerType.CANDIDAT, debut, fin)) {
            throw new TransitionNotAllowed("Le candidat n'est pas disponible pour cette période");
        }
        if (!availabilityRepo.estDisponible(organisationId, evaluateurId, AvailabilityOwnerType.EVALUATEUR, debut, fin)) {
            throw new TransitionNotAllowed("L'évaluateur n'est pas disponible pour cette période");
        }


        if (interviewRepo.existeConflitEvaluateur(organisationId, evaluateurId, interview.getScheduledStart(),
                InterviewStatut.SCHEDULED, interview.getHoraireInterview(), interview.getHoraireFin(), interviewId)) {
            throw new TransitionNotAllowed("L'évaluateur possède déjà un entretien à cette période");
        }
        if (interviewRepo.existeConflitCandidat(organisationId, candidatId, interview.getScheduledStart(),
                InterviewStatut.SCHEDULED, interview.getHoraireInterview(), interview.getHoraireFin(), interviewId)) {
            throw new TransitionNotAllowed("Le candidat possède déjà un entretien à cette période");
        }
    }
}
