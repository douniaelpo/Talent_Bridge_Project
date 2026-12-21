package com.talentbridge.controller.web;

import com.talentbridge.dto.EtapeRequest;
import com.talentbridge.dto.WorkflowRequest;
import com.talentbridge.entity.OrganisationWorkflow;
import com.talentbridge.enums.WorkflowStageType;
import com.talentbridge.service.OrganisationWorkflowService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static com.talentbridge.service.UtilisateurConnecte.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/workflows")
public class RecruteurWorkflowWebController {

    private final OrganisationWorkflowService workflowService;
    private final UtilisateurConnecte utilisateurConnecte;



    @GetMapping
    public String liste(Model model) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUTEUR, MANAGER, ADMIN).getOrganisation().getId();
        model.addAttribute("workflows", workflowService.getWorkflowsByOrganisation(organisationId));
        model.addAttribute("workflow", new WorkflowRequest());
        return "recruteur/workflows";
    }



    @PostMapping
    public String creer(@ModelAttribute("workflow") WorkflowRequest workflow, RedirectAttributes redirect) {
        Long organisationId = utilisateurConnecte.getAppartenance(MANAGER, ADMIN).getOrganisation().getId();

        try {
            OrganisationWorkflow cree = workflowService.creerWorkflow(organisationId, workflow.getNom(), workflow.getDescription());
            return "redirect:/recruteur/workflows/" + cree.getId();
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/recruteur/workflows";
        }
    }



    @GetMapping("/{workflowId}")
    public String detail(@PathVariable Long workflowId, Model model) {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUTEUR, MANAGER, ADMIN).getOrganisation().getId();
        model.addAttribute("workflow", workflowService.getWorkflowById(workflowId, organisationId));
        model.addAttribute("etapes", workflowService.getEtapes(workflowId, organisationId));
        model.addAttribute("etape", new EtapeRequest());
        model.addAttribute("types", WorkflowStageType.values());
        return "recruteur/workflow-detail";
    }



    @PostMapping("/{workflowId}/etapes")
    public String ajouterEtape(@PathVariable Long workflowId, @ModelAttribute("etape") EtapeRequest etape,
                               RedirectAttributes redirect) {
        Long organisationId = utilisateurConnecte.getAppartenance(MANAGER, ADMIN).getOrganisation().getId();

        try {
            workflowService.ajouterEtape(organisationId, workflowId, etape.getNom(), etape.getStageType(), etape.getOrdre());
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/workflows/" + workflowId;
    }



    @PostMapping("/{workflowId}/activer")
    public String activer(@PathVariable Long workflowId, RedirectAttributes redirect) {
        Long organisationId = utilisateurConnecte.getAppartenance(MANAGER, ADMIN).getOrganisation().getId();

        try {
            workflowService.activerWorkflow(organisationId, workflowId);
            redirect.addFlashAttribute("message", "Workflow active.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/workflows/" + workflowId;
    }
}
