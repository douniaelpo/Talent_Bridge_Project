package com.talentbridge.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import com.talentbridge.service.CurrentOrganisation;
import com.talentbridge.dto.RequiredCompetencyRequest;
import com.talentbridge.entity.RequiredCompetency;
import com.talentbridge.service.RequiredCompetencyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talentbridge/offerVersions")
@CrossOrigin(origins = "http://localhost:3000")
public class RequiredCompetencyController {

    private final RequiredCompetencyService service;
    private final CurrentOrganisation currentOrganisation;

    public RequiredCompetencyController(
            RequiredCompetencyService service,
            CurrentOrganisation currentOrganisation) {

        this.service = service;
        this.currentOrganisation = currentOrganisation;
    }

    @PostMapping("/{versionId}/competencies")
    public RequiredCompetency addCompetency(
            @PathVariable Long versionId,
            @Valid @RequestBody RequiredCompetencyRequest request) {
        return service.addCompetency(versionId, request, currentOrganisation.staffId());
    }

    @GetMapping("/{versionId}/competencies")
    public List<RequiredCompetency> getCompetencies(@PathVariable Long versionId) {
        return service.getCompetencies(versionId, currentOrganisation.findStaffId().orElse(null));
    }

    @DeleteMapping("/{versionId}/competencies/{competencyId}")
    public void removeCompetency(
            @PathVariable Long versionId,
            @PathVariable Long competencyId) {
        service.removeCompetency(versionId, competencyId, currentOrganisation.staffId());
    }
}
