package com.talentbridge.controller;

import com.talentbridge.service.UtilisateurConnecte;
import com.talentbridge.dto.MatchingCriteriaRequest;
import com.talentbridge.dto.MatchingResultResponse;
import com.talentbridge.entity.MatchingCriteriaVersion;
import com.talentbridge.service.MatchingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;

@RestController
@RequestMapping("/talentbridge/matching")
public class MatchingController {

    private final MatchingService service;
    private final UtilisateurConnecte utilisateurConnecte;

    public MatchingController(
            MatchingService service,
            UtilisateurConnecte utilisateurConnecte) {

        this.service = service;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @PostMapping("/criteria")
    public MatchingCriteriaVersion createCriteria(
            @Valid @RequestBody MatchingCriteriaRequest request) {

        return service.createCriteria(request, organisation());
    }

    @PostMapping("/criteria/{id}/versions")
    public MatchingCriteriaVersion createNewCriteriaVersion(
            @PathVariable Long id,
            @Valid @RequestBody MatchingCriteriaRequest request) {
        return service.createNewCriteriaVersion(id, request, organisation());
    }

    @GetMapping("/criteria/{id}/versions")
    public List<MatchingCriteriaVersion> getCriteriaVersions(@PathVariable Long id) {
        return service.getCriteriaVersions(id, organisation());
    }

    @PostMapping("/calculate")
    public MatchingResultResponse calculate(
            @RequestParam Long candidateId,
            @RequestParam Long offerVersionId,
            @RequestParam(required = false) Long criteriaVersionId) {
        return service.calculate(candidateId, offerVersionId, criteriaVersionId, organisation());
    }

    @GetMapping("/results/offerVersion/{offerVersionId}")
    public List<MatchingResultResponse> getResultsByOfferVersion(
            @PathVariable Long offerVersionId) {
        return service.getResultsByOfferVersion(offerVersionId, organisation());
    }

    @GetMapping("/results/candidate/{candidateId}")
    public List<MatchingResultResponse> getResultsByCandidate(
            @PathVariable Long candidateId) {
        return service.getResultsByCandidate(candidateId, organisation());
    }

    private Long organisation() {
        return utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
    }
}
