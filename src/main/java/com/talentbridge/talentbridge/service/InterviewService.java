
package com.talentbridge.talentbridge.service;

import com.talentbridge.talentbridge.entity.Application;
import com.talentbridge.talentbridge.entity.Interview;
import com.talentbridge.talentbridge.entity.WorkflowStage;
import com.talentbridge.talentbridge.enums.ApplicationStatut;
import com.talentbridge.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.talentbridge.enums.InterviewStatut;
import com.talentbridge.talentbridge.enums.WorkflowStageType;
import com.talentbridge.talentbridge.exception.ObjectNotFound;
import com.talentbridge.talentbridge.exception.ParameterNotFound;
import com.talentbridge.talentbridge.exception.TransitionNotAllowed;
import com.talentbridge.talentbridge.repository.ApplicationRepository;
import com.talentbridge.talentbridge.repository.AvailabilityRepository;
import com.talentbridge.talentbridge.repository.InterviewRepository;
import com.talentbridge.talentbridge.repository.WorkflowStageRepository;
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

        if (interview == null) {
            throw new ParameterNotFound("Les informations de l'entretien sont obligatoires");
        }

        if (interview.getApplication() == null || interview.getApplication().getId() == null) {
            throw new ParameterNotFound("La candidature est obligatoire");
        }

        if (interview.getOrganisationId() == null || interview.getOrganisationId() <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est invalide");
        }

        if (interview.getEvaluateurId() == null || interview.getEvaluateurId() <= 0) {
            throw new ParameterNotFound("L'id de l'évaluateur est invalide");
        }

        if (interview.getScheduledStart() == null || interview.getHoraireInterview() == null || interview.getHoraireFin() == null) {
            throw new ParameterNotFound("La date et les horaires de l'entretien sont obligatoires");
        }

        if (!interview.getHoraireFin().isAfter(interview.getHoraireInterview())) {
            throw new ParameterNotFound("L'heure de fin doit être après l'heure de début");
        }

        Application application = appRepo.findById(interview.getApplication().getId())
                .orElseThrow(() -> new ObjectNotFound("Candidature introuvable"));

        if (application.getOrganisationId() == null || !application.getOrganisationId().equals(interview.getOrganisationId())) {
            throw new TransitionNotAllowed("Cette candidature n'appartient pas à cette organisation");
        }

        if (application.getCandidatId() == null || application.getCandidatId() <= 0) {
            throw new TransitionNotAllowed("La candidature ne possède pas de candidat valide");
        }

        if (application.getStatut() != ApplicationStatut.EN_ATTENTE) {
            throw new TransitionNotAllowed("Cette candidature est déjà clôturée");
        }

        if (interview.getWorkflowStage() == null || interview.getWorkflowStage().getId() == null) {
            throw new ParameterNotFound("L'étape du workflow est obligatoire");
        }

        WorkflowStage stage = stageRepo.findById(interview.getWorkflowStage().getId())
                .orElseThrow(() -> new ObjectNotFound("Étape du workflow introuvable"));

        verifierEtapeEntretien(application, stage);
        verifierDisponibiliteEtConflits(application, interview, null);

        interview.setApplication(application);
        interview.setWorkflowStage(stage);
        interview.setStatut(InterviewStatut.SCHEDULED);

        return interviewRepo.save(interview);
    }




    @Transactional
    public Interview modifierInterview(Long interviewId, Long organisationId, Interview nouvellesInformations) {

        if (interviewId == null || interviewId <= 0 || organisationId == null || organisationId <= 0 || nouvellesInformations == null) {
            throw new ParameterNotFound("Les informations de modification sont invalides");
        }

        Interview interview = interviewRepo.findByIdAndOrganisationId(interviewId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Entretien introuvable avec l'id : " + interviewId));

        if (interview.getStatut() != InterviewStatut.SCHEDULED) {
            throw new TransitionNotAllowed("Seuls les entretiens programmés peuvent être modifiés");
        }

        if (nouvellesInformations.getApplication() == null || nouvellesInformations.getApplication().getId() == null ||
                !nouvellesInformations.getApplication().getId().equals(interview.getApplication().getId())) {
            throw new TransitionNotAllowed("La candidature d'un entretien ne peut pas être modifiée");
        }

        if (nouvellesInformations.getOrganisationId() == null ||
                !nouvellesInformations.getOrganisationId().equals(organisationId)) {
            throw new TransitionNotAllowed("L'organisation d'un entretien ne peut pas être modifiée");
        }

        if (nouvellesInformations.getEvaluateurId() == null || nouvellesInformations.getEvaluateurId() <= 0) {
            throw new ParameterNotFound("L'id de l'évaluateur est invalide");
        }

        if (nouvellesInformations.getScheduledStart() == null ||
                nouvellesInformations.getHoraireInterview() == null ||
                nouvellesInformations.getHoraireFin() == null) {
            throw new ParameterNotFound("La date et les horaires de l'entretien sont obligatoires");
        }

        if (!nouvellesInformations.getHoraireFin().isAfter(nouvellesInformations.getHoraireInterview())) {
            throw new ParameterNotFound("L'heure de fin doit être après l'heure de début");
        }

        Application application = appRepo.findById(interview.getApplication().getId())
                .orElseThrow(() -> new ObjectNotFound("Candidature introuvable"));

        if (application.getOrganisationId() == null || !application.getOrganisationId().equals(organisationId)) {
            throw new TransitionNotAllowed("Cette candidature n'appartient pas à cette organisation");
        }

        if (application.getStatut() != ApplicationStatut.EN_ATTENTE) {
            throw new TransitionNotAllowed("Cette candidature est déjà clôturée");
        }

        if (nouvellesInformations.getWorkflowStage() == null ||
                nouvellesInformations.getWorkflowStage().getId() == null) {
            throw new ParameterNotFound("L'étape du workflow est obligatoire");
        }

        WorkflowStage stage = stageRepo.findById(nouvellesInformations.getWorkflowStage().getId())
                .orElseThrow(() -> new ObjectNotFound("Étape du workflow introuvable"));

        verifierEtapeEntretien(application, stage);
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






    private void verifierEtapeEntretien(Application application, WorkflowStage stage) {

        if (application.getWorkflow() == null || application.getWorkflow().getId() == null ||
                stage.getWorkflow() == null || stage.getWorkflow().getId() == null ||
                !application.getWorkflow().getId().equals(stage.getWorkflow().getId())) {
            throw new TransitionNotAllowed("Cette étape n'appartient pas au workflow de la candidature");
        }

        if (stage.getStageType() != WorkflowStageType.ENTRETIEN) {
            throw new TransitionNotAllowed("L'entretien doit être associé à une étape de type ENTRETIEN");
        }

        if (application.getCurrentStage() == null ||
                !application.getCurrentStage().getId().equals(stage.getId())) {
            throw new TransitionNotAllowed("L'entretien doit être associé à l'étape actuelle de la candidature");
        }
    }





    private void verifierDisponibiliteEtConflits(Application application, Interview interview, Long interviewId) {

        LocalDateTime debut = LocalDateTime.of(interview.getScheduledStart(), interview.getHoraireInterview());
        LocalDateTime fin = LocalDateTime.of(interview.getScheduledStart(), interview.getHoraireFin());

        if (!availabilityRepo.estDisponible(interview.getOrganisationId(), application.getCandidatId(), AvailabilityOwnerType.CANDIDAT, debut, fin)) {
            throw new TransitionNotAllowed("Le candidat n'est pas disponible pour cette période");
        }

        if (!availabilityRepo.estDisponible(interview.getOrganisationId(), interview.getEvaluateurId(), AvailabilityOwnerType.EVALUATEUR, debut, fin)) {
            throw new TransitionNotAllowed("L'évaluateur n'est pas disponible pour cette période");
        }

        if (interviewRepo.existeConflitEvaluateur(interview.getOrganisationId(), interview.getEvaluateurId(), interview.getScheduledStart(),
                InterviewStatut.SCHEDULED, interview.getHoraireInterview(), interview.getHoraireFin(), interviewId)) {
            throw new TransitionNotAllowed("L'évaluateur possède déjà un entretien à cette période");
        }

        if (interviewRepo.existeConflitCandidat(interview.getOrganisationId(), application.getCandidatId(), interview.getScheduledStart(),
                InterviewStatut.SCHEDULED, interview.getHoraireInterview(), interview.getHoraireFin(), interviewId)) {
            throw new TransitionNotAllowed("Le candidat possède déjà un entretien à cette période");
        }
    }






    @Transactional
    public Interview annulerInterview(Long interviewId, Long organisationId) {

        if (interviewId == null || interviewId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les informations sont invalides");
        }

        Interview interview = interviewRepo.findByIdAndOrganisationId(interviewId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Entretien introuvable avec l'id : " + interviewId));

        if (interview.getStatut() != InterviewStatut.SCHEDULED) {
            throw new TransitionNotAllowed("Seuls les entretiens programmés peuvent être annulés");
        }

        interview.setStatut(InterviewStatut.CANCELLED);

        return interviewRepo.save(interview);
    }





    @Transactional
    public Interview terminerInterview(Long interviewId, Long organisationId) {

        if (interviewId == null || interviewId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les informations sont invalides");
        }

        Interview interview = interviewRepo.findByIdAndOrganisationId(interviewId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Entretien introuvable avec l'id : " + interviewId));

        if (interview.getStatut() != InterviewStatut.SCHEDULED) {
            throw new TransitionNotAllowed("Seuls les entretiens programmés peuvent être terminés");
        }

        interview.setStatut(InterviewStatut.COMPLETED);

        return interviewRepo.save(interview);
    }






    public Interview getInterviewById(Long interviewId, Long organisationId) {

        if (interviewId == null || interviewId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les informations sont invalides");
        }

        return interviewRepo.findByIdAndOrganisationId(interviewId, organisationId)
                .orElseThrow(() -> new ObjectNotFound("Entretien introuvable avec l'id : " + interviewId));
    }





    public List<Interview> getInterviewsByApplicationId(Long applicationId, Long organisationId) {

        if (applicationId == null || applicationId <= 0 || organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("Les informations sont invalides");
        }

        return interviewRepo.findByOrganisationIdAndApplication_Id(organisationId, applicationId);
    }





    public List<Interview> getAllInterviews(Long organisationId) {

        if (organisationId == null || organisationId <= 0) {
            throw new ParameterNotFound("L'id de l'organisation est invalide");
        }

        return interviewRepo.findByOrganisationId(organisationId);
    }
}
