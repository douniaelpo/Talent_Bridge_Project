package com.talentbridge.controller;


import com.talentbridge.dto.JobOfferRequest;
import com.talentbridge.entity.JobOffer;
import com.talentbridge.entity.JobOfferVersion;
import com.talentbridge.service.JobOfferService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;


@RestController
@RequestMapping("/api/v1/offers")

public class JobOfferController {
    private final JobOfferService service;
    public JobOfferController(JobOfferService service){
        this.service = service;
    }

    @GetMapping("/search")
    public List<JobOfferVersion> searchOffers(
            @RequestParam String keyword) {

        return service.searchOffers(keyword);
    }

    @PostMapping
    public JobOffer createOffer(
            @Valid @RequestBody JobOfferRequest request){
        return service.createOffer(request,1L);
    }

    @GetMapping
    public List<JobOffer> getAllOffers(){
        return service.getAllOffers();
    }

    @GetMapping("/{id}")
    public JobOffer getOffer(@PathVariable Long id){
        return service.getOfferById(id);
}

    @PostMapping("/{id}/versions")
    public JobOffer publishOffer(@PathVariable Long id){
        return service.publishOffer(id);
    }



}
