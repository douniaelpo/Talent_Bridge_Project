package com.talentbridge.controller;

import com.talentbridge.service.UtilisateurConnecte;
import com.talentbridge.dto.JobOfferRequest;
import com.talentbridge.entity.JobOffer;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.service.JobOfferService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;

@RestController
@RequestMapping("/talentbridge/jobOffers")

public class JobOfferController {

    private final JobOfferService service;
    private final UtilisateurConnecte utilisateurConnecte;

    public JobOfferController(
            JobOfferService service,
            UtilisateurConnecte utilisateurConnecte) {

        this.service = service;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping("/search")
    public List<JobOfferVersion> searchOffers(@RequestParam String keyword) {
        return service.searchOffers(keyword);
    }

    @PostMapping
    public JobOffer createOffer(@Valid @RequestBody JobOfferRequest request) {
        return service.createOffer(request, organisation());
    }

    @GetMapping
    public List<JobOffer> getAllOffers() {
        return service.getAllOffers(organisation());
    }

    @GetMapping("/{id}")
    public JobOffer getOffer(@PathVariable Long id) {
        return service.getOfferById(id, organisation());
    }

    @PostMapping("/{id}/versions")
    public JobOfferVersion createNewVersion(
            @PathVariable Long id,
            @Valid @RequestBody JobOfferRequest request) {
        return service.createNewVersion(id, request, organisation());
    }

    @GetMapping("/{id}/versions")
    public List<JobOfferVersion> getVersions(@PathVariable Long id) {
        return service.getOfferVersions(id, organisation());
    }

    @PatchMapping("/{id}/publish")
    public JobOffer publishOffer(@PathVariable Long id) {
        return service.publishOffer(id, organisation());
    }

    private Long organisation() {
        return utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
    }
}
