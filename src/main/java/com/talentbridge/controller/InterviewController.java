package com.talentbridge.controller;


import com.talentbridge.dto.InterviewRequest;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.Interview;
import com.talentbridge.entity.WorkflowStage;
import com.talentbridge.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/interviews")
public class InterviewController {
    private final InterviewService interviewService;

    @PostMapping
    public Interview programmerInterview(@RequestParam Long organisationId,
                                         @RequestBody InterviewRequest request) {
        return interviewService.programmerInterview(creerInterview(organisationId, request));
    }

    @PutMapping("/{interviewId}")
    public Interview modifierInterview(@RequestParam Long organisationId, @PathVariable Long interviewId,
                                       @RequestBody InterviewRequest request) {
        return interviewService.modifierInterview(interviewId, organisationId, creerInterview(organisationId, request));
    }

    @PutMapping("/{interviewId}/annuler")
    public Interview annulerInterview(@RequestParam Long organisationId, @PathVariable Long interviewId) {
        return interviewService.annulerInterview(interviewId, organisationId);
    }

    @PutMapping("/{interviewId}/terminer")
    public Interview terminerInterview(@RequestParam Long organisationId, @PathVariable Long interviewId) {
        return interviewService.terminerInterview(interviewId, organisationId);
    }

    @GetMapping("/{interviewId}")
    public Interview getInterviewById(@RequestParam Long organisationId, @PathVariable Long interviewId) {
        return interviewService.getInterviewById(interviewId, organisationId);
    }

    @GetMapping
    public List<Interview> getAllInterviews(@RequestParam Long organisationId) {
        return interviewService.getAllInterviews(organisationId);
    }

    @GetMapping("/application/{applicationId}")
    public List<Interview> getInterviewsByApplication(@RequestParam Long organisationId,
                                                      @PathVariable Long applicationId) {
        return interviewService.getInterviewsByApplicationId(applicationId, organisationId);
    }

    private Interview creerInterview(Long organisationId, InterviewRequest request) {
        Application application = new Application();
        application.setId(request.getApplicationId());

        WorkflowStage stage = new WorkflowStage();
        stage.setId(request.getWorkflowStageId());

        Interview interview = new Interview();
        interview.setOrganisationId(organisationId);
        interview.setApplication(application);
        interview.setWorkflowStage(stage);
        interview.setEvaluateurId(request.getEvaluateurId());
        interview.setRecruteurId(request.getRecruteurId());
        interview.setScheduledStart(request.getDate());
        interview.setHoraireInterview(request.getHoraireInterview());
        interview.setHoraireFin(request.getHoraireFin());
        interview.setLocalisation(request.getLocalisation());
        interview.setNotes(request.getNotes());

        return interview;
    }



}
