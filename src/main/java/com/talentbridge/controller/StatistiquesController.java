package com.talentbridge.controller;


import com.talentbridge.dto.RecruitmentStatistiquesDTO;
import com.talentbridge.service.RecruitmentStatistiquesService;
import com.talentbridge.service.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import static com.talentbridge.enums.RoleType.*;


@RequiredArgsConstructor

@RestController
@RequestMapping("/talentbridge/statistiques")
public class StatistiquesController {
    private final RecruitmentStatistiquesService statistiquesService;
    private final UtilisateurConnecte utilisateurConnecte;

    @GetMapping
    public RecruitmentStatistiquesDTO getStatistiques() {
        Long organisationId = utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER).getOrganisation().getId();
        return statistiquesService.getStatistiques(organisationId);
    }



}
