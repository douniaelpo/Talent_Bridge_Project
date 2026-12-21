package com.talentbridge.controller;


import com.talentbridge.dto.RecruitmentStatistiquesDTO;
import com.talentbridge.service.RecruitmentStatistiquesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/statistiques")
public class StatistiquesController {
    private final RecruitmentStatistiquesService statistiquesService;

    @GetMapping
    public RecruitmentStatistiquesDTO getStatistiques(@RequestParam Long organisationId) {
        return statistiquesService.getStatistiques(organisationId);
    }



}
