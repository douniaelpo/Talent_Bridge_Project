package com.talentbridge.service;

import com.talentbridge.dto.CreneauDTO;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Availability;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.Interview;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.enums.ApplicationStatut;
import com.talentbridge.enums.AvailabilityOwnerType;
import com.talentbridge.enums.RoleType;
import com.talentbridge.enums.InterviewStatut;
import com.talentbridge.enums.Recommendation;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.exception.BusinessRuleException;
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
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable"));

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
            throw new BusinessRuleException("Seuls les entretiens programmés peuvent être modifiés");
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






    @Transactional
    public Interview terminerInterview(Long interviewId, Long organisationId, Utilisateur evaluateur,
                                       String compteRendu, Recommendation avis) {

        Interview interview = getInterviewById(interviewId, organisationId);

        if (!interview.getEvaluateur().getId().equals(evaluateur.getId())) {
            throw new BusinessRuleException("Seul l'evaluateur de cet entretien peut le terminer");
        }
        if (compteRendu == null || compteRendu.isBlank()) {
            throw new BusinessRuleException("Le compte rendu est obligatoire");
        }

        interview.setCompteRendu(compteRendu);
        interview.setAvis(avis);

        return changerStatut(interviewId, organisationId, InterviewStatut.COMPLETED);
    }





    public Interview getInterviewById(Long interviewId, Long organisationId) {
        return interviewRepo.findByIdAndOrganisationId(interviewId, organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Entretien introuvable"));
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
            throw new BusinessRuleException("Seuls les entretiens programmés peuvent être annulés ou terminés");
        }
        interview.setStatut(nouveauStatut);
        return interviewRepo.save(interview);
    }





    private void verifierHoraires(Interview interview) {
        if (interview.getEvaluateur() == null || interview.getEvaluateur().getId() == null) {
            throw new BusinessRuleException("L'évaluateur est obligatoire");
        }
        if (interview.getScheduledStart() == null || interview.getHoraireInterview() == null
                || interview.getHoraireFin() == null) {
            throw new BusinessRuleException("La date et les horaires de l'entretien sont obligatoires");
        }
        if (!interview.getHoraireFin().isAfter(interview.getHoraireInterview())) {
            throw new BusinessRuleException("L'heure de fin doit être après l'heure de début");
        }
    }






    private Utilisateur chargerEvaluateur(Long evaluateurId, Organisation organisation) {
        Utilisateur evaluateur = utilisateurRepo.findById(evaluateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Evaluateur introuvable"));

        if (appartenanceRepo.findByUtilisateurAndOrganisationAndActiveTrue(evaluateur, organisation).isEmpty()) {
            throw new ResourceNotFoundException("Evaluateur introuvable");
        }
        return evaluateur;
    }






    private WorkflowStage getStage(Interview interview) {
        if (interview.getWorkflowStage() == null || interview.getWorkflowStage().getId() == null) {
            throw new BusinessRuleException("L'étape du workflow est obligatoire");
        }
        return stageRepo.findById(interview.getWorkflowStage().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Étape du workflow introuvable"));
    }






    private void verifierCandidatureEtEtape(Application application, WorkflowStage stage) {
        if (application.getStatut() != ApplicationStatut.EN_ATTENTE) {
            throw new BusinessRuleException("Cette candidature est déjà clôturée");
        }
        if (stage.getStageType() != WorkflowStageType.ENTRETIEN
                && stage.getStageType() != WorkflowStageType.EVALUATION_TECHNIQUE) {
            throw new BusinessRuleException("Un entretien se programme seulement a une etape d'entretien ou d'evaluation technique");
        }
        if (!application.getCurrentStage().getId().equals(stage.getId())) {
            throw new BusinessRuleException("L'entretien doit être associé à l'étape actuelle de la candidature");
        }
    }





    private void verifierDisponibiliteEtConflits(Application application, Interview interview, Long interviewId) {
        Long evaluateurId = interview.getEvaluateur().getId();
        Long candidatId = application.getCandidat().getId();
        Long candidatUtilisateurId = application.getCandidat().getUtilisateur().getId();


        availabilityRepo.verrouillerDisponibilites(evaluateurId, AvailabilityOwnerType.EVALUATEUR);
        availabilityRepo.verrouillerDisponibilites(candidatUtilisateurId, AvailabilityOwnerType.CANDIDAT);

        LocalDateTime debut = LocalDateTime.of(interview.getScheduledStart(), interview.getHoraireInterview());
        LocalDateTime fin = LocalDateTime.of(interview.getScheduledStart(), interview.getHoraireFin());
        if (!availabilityRepo.estDisponible(candidatUtilisateurId, AvailabilityOwnerType.CANDIDAT, debut, fin)) {
            throw new BusinessRuleException("Le candidat n'est pas disponible pour cette période");
        }
        if (!availabilityRepo.estDisponible(evaluateurId, AvailabilityOwnerType.EVALUATEUR, debut, fin)) {
            throw new BusinessRuleException("L'évaluateur n'est pas disponible pour cette période");
        }


        if (interviewRepo.existeConflitEvaluateur(evaluateurId, interview.getScheduledStart(),
                InterviewStatut.SCHEDULED, interview.getHoraireInterview(), interview.getHoraireFin(), interviewId)) {
            throw new BusinessRuleException("L'évaluateur possède déjà un entretien à cette période");
        }

        if (interviewRepo.existeConflitCandidat(candidatId, interview.getScheduledStart(),
                InterviewStatut.SCHEDULED, interview.getHoraireInterview(), interview.getHoraireFin(), interviewId)) {
            throw new BusinessRuleException("Le candidat possède déjà un entretien à cette période");


        }
    }






    public List<CreneauDTO> trouverCreneaux(Long applicationId, Long organisationId, Long evaluateurId, int dureeMinutes) {

        Application application = appRepo.findByIdAndOrganisationId(applicationId, organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable"));

        Utilisateur evaluateur = chargerEvaluateur(evaluateurId, application.getOrganisation());
        Long candidatId = application.getCandidat().getId();
        Long candidatUtilisateurId = application.getCandidat().getUtilisateur().getId();

        List<Availability> dispoCandidat = availabilityRepo.findByOwnerIdAndOwnerType(candidatUtilisateurId, AvailabilityOwnerType.CANDIDAT);
        List<Availability> dispoEvaluateur = availabilityRepo.findByOwnerIdAndOwnerType(evaluateur.getId(), AvailabilityOwnerType.EVALUATEUR);

        List<CreneauDTO> creneaux = new ArrayList<>();

        for (Availability c : dispoCandidat) {
            for (Availability e : dispoEvaluateur) {

                LocalDateTime debut = c.getStartDateTime().isAfter(e.getStartDateTime()) ? c.getStartDateTime() : e.getStartDateTime();
                LocalDateTime fin = c.getEndDateTime().isBefore(e.getEndDateTime()) ? c.getEndDateTime() : e.getEndDateTime();

                while (!debut.plusMinutes(dureeMinutes).isAfter(fin)) {

                    LocalDateTime finCreneau = debut.plusMinutes(dureeMinutes);

                    if (debut.isAfter(LocalDateTime.now())
                            && debut.toLocalDate().equals(finCreneau.toLocalDate())
                            && !interviewRepo.existeConflitEvaluateur(evaluateur.getId(), debut.toLocalDate(), InterviewStatut.SCHEDULED,
                                    debut.toLocalTime(), finCreneau.toLocalTime(), null)
                            && !interviewRepo.existeConflitCandidat(candidatId, debut.toLocalDate(), InterviewStatut.SCHEDULED,
                                    debut.toLocalTime(), finCreneau.toLocalTime(), null)) {

                        creneaux.add(new CreneauDTO(debut.toLocalDate(), debut.toLocalTime(), finCreneau.toLocalTime()));
                    }

                    debut = finCreneau;
                }
            }
        }
        return creneaux;
    }






    public List<Utilisateur> getEvaluateurs(Organisation organisation) {

        List<Utilisateur> evaluateurs = new ArrayList<>();

        for (Appartenance appartenance : appartenanceRepo.findByOrganisation(organisation)) {
            if (appartenance.isActive() && appartenance.getRole() == RoleType.EVALUATOR) {
                evaluateurs.add(appartenance.getUtilisateur());
            }
        }
        return evaluateurs;
    }
}
