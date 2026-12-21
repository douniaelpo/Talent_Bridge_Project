package com.talentbridge.controller;

import com.talentbridge.service.CurrentOrganisation;
import com.talentbridge.dto.MatchingCriteriaRequest;
import com.talentbridge.dto.MatchingResultResponse;
import com.talentbridge.entity.MatchingCriteriaVersion;
import com.talentbridge.service.MatchingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talentbridge/matching")
@CrossOrigin("http://localhost:3000")
public class MatchingController {

    private final MatchingService service;
    private final CurrentOrganisation currentOrganisation;

    public MatchingController(
            MatchingService service,
            CurrentOrganisation currentOrganisation) {

        this.service = service;
        this.currentOrganisation = currentOrganisation;
    }

    @PostMapping("/criteria")
    public MatchingCriteriaVersion createCriteria(
            @Valid @RequestBody MatchingCriteriaRequest request) {

        return service.createCriteria(request, currentOrganisation.staffId());
    }

    @PostMapping("/criteria/{id}/versions")
    public MatchingCriteriaVersion createNewCriteriaVersion(
            @PathVariable Long id,
            @Valid @RequestBody MatchingCriteriaRequest request) {
        return service.createNewCriteriaVersion(id, request, currentOrganisation.staffId());
    }

    @GetMapping("/criteria/{id}/versions")
    public List<MatchingCriteriaVersion> getCriteriaVersions(@PathVariable Long id) {
        return service.getCriteriaVersions(id, currentOrganisation.staffId());
    }

    @PostMapping("/calculate")
    public MatchingResultResponse calculate(
            @RequestParam Long candidateId,
            @RequestParam Long offerVersionId,
            @RequestParam Long criteriaVersionId) {
        return service.calculate(candidateId, offerVersionId, criteriaVersionId, currentOrganisation.staffId());
    }

    @GetMapping("/results/offerVersion/{offerVersionId}")
    public List<MatchingResultResponse> getResultsByOfferVersion(
            @PathVariable Long offerVersionId) {
        return service.getResultsByOfferVersion(offerVersionId, currentOrganisation.staffId());
    }

    @GetMapping("/results/candidate/{candidateId}")
    public List<MatchingResultResponse> getResultsByCandidate(
            @PathVariable Long candidateId) {
        return service.getResultsByCandidate(candidateId, currentOrganisation.staffId());
    }
}
