package com.talentbridge.controller;


import com.talentbridge.dto.CreneauDTO;
import com.talentbridge.dto.InterviewRequest;
import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.Interview;
import com.talentbridge.entity.Utilisateur;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.service.InterviewService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/interviews")
public class InterviewController {
    private final InterviewService interviewService;
    private final UtilisateurConnecte utilisateurConnecte;

    @PostMapping
    public Interview programmerInterview(@RequestBody InterviewRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        return interviewService.programmerInterview(creerInterview(appartenance, request));
    }

    @PutMapping("/{interviewId}")
    public Interview modifierInterview(@PathVariable Long interviewId, @RequestBody InterviewRequest request) {
        Appartenance appartenance = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER);
        return interviewService.modifierInterview(interviewId, appartenance.getOrganisation().getId(),
                creerInterview(appartenance, request));
    }

    @PutMapping("/{interviewId}/annuler")
    public Interview annulerInterview(@PathVariable Long interviewId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        return interviewService.annulerInterview(interviewId, organisationId);
    }

    @PutMapping("/{interviewId}/terminer")
    public Interview terminerInterview(@PathVariable Long interviewId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, EVALUATOR)
                .getOrganisation().getId();
        return interviewService.terminerInterview(interviewId, organisationId);
    }

    @GetMapping("/creneaux")
    public List<CreneauDTO> trouverCreneaux(@RequestParam Long applicationId, @RequestParam Long evaluateurId,
                                            @RequestParam(defaultValue = "60") int duree) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        return interviewService.trouverCreneaux(applicationId, organisationId, evaluateurId, duree);
    }

    @GetMapping("/{interviewId}")
    public Interview getInterviewById(@PathVariable Long interviewId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, EVALUATOR)
                .getOrganisation().getId();
        return interviewService.getInterviewById(interviewId, organisationId);
    }

    @GetMapping
    public List<Interview> getAllInterviews() {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, EVALUATOR)
                .getOrganisation().getId();
        return interviewService.getAllInterviews(organisationId);
    }

    @GetMapping("/application/{applicationId}")
    public List<Interview> getInterviewsByApplication(@PathVariable Long applicationId) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, EVALUATOR)
                .getOrganisation().getId();
        return interviewService.getInterviewsByApplicationId(applicationId, organisationId);
    }

    private Interview creerInterview(Appartenance appartenance, InterviewRequest request) {
        Application application = new Application();
        application.setId(request.getApplicationId());

        WorkflowStage stage = new WorkflowStage();
        stage.setId(request.getWorkflowStageId());

        Utilisateur evaluateur = new Utilisateur();
        evaluateur.setId(request.getEvaluateurId());

        Interview interview = new Interview();
        interview.setOrganisation(appartenance.getOrganisation());
        interview.setApplication(application);
        interview.setWorkflowStage(stage);
        interview.setEvaluateur(evaluateur);
        interview.setRecruteur(appartenance.getUtilisateur());
        interview.setScheduledStart(request.getDate());
        interview.setHoraireInterview(request.getHoraireInterview());
        interview.setHoraireFin(request.getHoraireFin());
        interview.setLocalisation(request.getLocalisation());
        interview.setNotes(request.getNotes());

        return interview;
    }



}
