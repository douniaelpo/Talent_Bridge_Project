package com.talentbridge.controller;

import com.talentbridge.service.UtilisateurConnecte;
import com.talentbridge.dto.SkillRelationshipRequest;
import com.talentbridge.entity.SkillRelationship;
import com.talentbridge.service.SkillRelationshipService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;

@RestController
@RequestMapping("/talentbridge/skillRelationships")
public class SkillRelationshipController {

    private final SkillRelationshipService service;
    private final UtilisateurConnecte utilisateurConnecte;

    public SkillRelationshipController(
            SkillRelationshipService service,
            UtilisateurConnecte utilisateurConnecte) {

        this.service = service;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @PostMapping
    public SkillRelationship createRelationship(
            @Valid @RequestBody SkillRelationshipRequest request) {
        utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, PLATFORM_ADMIN);

        return service.createRelationship(request);
    }

    @GetMapping
    public List<SkillRelationship> getRelationshipsOfSkill(
            @RequestParam Long skillId) {

        return service.getRelationshipsOfSkill(skillId);
    }

    @DeleteMapping("/{id}")
    public void deleteRelationship(@PathVariable Long id) {
        utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, PLATFORM_ADMIN);
        service.deleteRelationship(id);
    }
}
