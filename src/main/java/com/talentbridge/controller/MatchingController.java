package com.talentbridge.controller;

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

    public MatchingController(MatchingService service) {
        this.service = service;
    }

    // criteria
    @PostMapping("/criteria")
    public MatchingCriteriaVersion createCriteria(
            @Valid @RequestBody MatchingCriteriaRequest request) {
        // temporary organization id until member 1's authentication is integrated
        return service.createCriteria(request, 1L);
    }

    @PostMapping("/criteria/{id}/versions")
    public MatchingCriteriaVersion createNewCriteriaVersion(
            @PathVariable Long id,
            @Valid @RequestBody MatchingCriteriaRequest request) {
        return service.createNewCriteriaVersion(id, request);
    }

    @GetMapping("/criteria/{id}/versions")
    public List<MatchingCriteriaVersion> getCriteriaVersions(@PathVariable Long id) {
        return service.getCriteriaVersions(id);
    }

    // calculation: how much a candidate matches the criteria for a certain job offer
    @PostMapping("/calculate")
    public MatchingResultResponse calculate(
            @RequestParam Long candidateId,
            @RequestParam Long offerVersionId,
            @RequestParam Long criteriaVersionId) {
        return service.calculate(candidateId, offerVersionId, criteriaVersionId);
    }

    // matching results: result of the calculation

    // for this offer version, show me all the matching results
    @GetMapping("/results/offerVersion/{offerVersionId}")
    public List<MatchingResultResponse> getResultsByOfferVersion(
            @PathVariable Long offerVersionId) {
        return service.getResultsByOfferVersion(offerVersionId);
    }

    // for this candidate, show me all the matching results
    @GetMapping("/results/candidate/{candidateId}")
    public List<MatchingResultResponse> getResultsByCandidate(
            @PathVariable Long candidateId) {
        return service.getResultsByCandidate(candidateId);
    }
}