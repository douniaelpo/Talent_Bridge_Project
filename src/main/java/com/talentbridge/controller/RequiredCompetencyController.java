package com.talentbridge.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import com.talentbridge.service.UtilisateurConnecte;
import com.talentbridge.dto.RequiredCompetencyRequest;
import com.talentbridge.entity.Organisation;
import com.talentbridge.entity.RequiredCompetency;
import com.talentbridge.service.RequiredCompetencyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;

@RestController
@RequestMapping("/talentbridge/offerVersions")
public class RequiredCompetencyController {

    private final RequiredCompetencyService service;
    private final UtilisateurConnecte utilisateurConnecte;

    public RequiredCompetencyController(
            RequiredCompetencyService service,
            UtilisateurConnecte utilisateurConnecte) {

        this.service = service;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @PostMapping("/{versionId}/competencies")
    public RequiredCompetency addCompetency(
            @PathVariable Long versionId,
            @Valid @RequestBody RequiredCompetencyRequest request) {
        return service.addCompetency(versionId, request, organisation());
    }

    @GetMapping("/{versionId}/competencies")
    public List<RequiredCompetency> getCompetencies(@PathVariable Long versionId) {
        Organisation organisation = utilisateurConnecte
                .getAppartenance(RECRUITER, COMPANY_MANAGER, CANDIDATE).getOrganisation();
        return service.getCompetencies(versionId, organisation == null ? null : organisation.getId());
    }

    @DeleteMapping("/{versionId}/competencies/{competencyId}")
    public void removeCompetency(
            @PathVariable Long versionId,
            @PathVariable Long competencyId) {
        service.removeCompetency(versionId, competencyId, organisation());
    }

    private Long organisation() {
        return utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
    }
}
