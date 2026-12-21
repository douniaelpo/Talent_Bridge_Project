package com.talentbridge.controller;

import com.talentbridge.service.UtilisateurConnecte;
import com.talentbridge.entity.Skill;
import com.talentbridge.service.SkillService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;

@RestController
@RequestMapping("/talentbridge/skills")
public class SkillController {

    private final SkillService service;
    private final UtilisateurConnecte utilisateurConnecte;

    public SkillController(
            SkillService service,
            UtilisateurConnecte utilisateurConnecte) {

        this.service = service;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping
    public List<Skill> getAllSkills() {
        return service.getAllSkills();
    }

    @PostMapping
    public Skill createSkill(
            @RequestBody Skill skill,
            @RequestParam Long categoryId) {
        utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, PLATFORM_ADMIN);

        return service.createSkill(skill, categoryId);
    }

    @GetMapping("/{id}")
    public Skill getSkill(@PathVariable Long id) {
        return service.getSkillById(id);
    }

    @GetMapping("/category/{categoryId}")
    public List<Skill> getSkillsByCategory(
            @PathVariable Long categoryId) {

        return service.getSkillsByCategory(categoryId);
    }

    @DeleteMapping("/{id}")
    public void deleteSkill(@PathVariable Long id) {
        utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, PLATFORM_ADMIN);
        service.deleteSkill(id);
    }
}
