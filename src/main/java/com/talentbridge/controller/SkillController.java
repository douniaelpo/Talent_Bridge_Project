package com.talentbridge.controller;

import com.talentbridge.service.CurrentOrganisation;
import com.talentbridge.entity.Skill;
import com.talentbridge.service.SkillService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talentbridge/skills")
@CrossOrigin(origins = "http://localhost:3000")
public class SkillController {

    private final SkillService service;
    private final CurrentOrganisation currentOrganisation;

    public SkillController(
            SkillService service,
            CurrentOrganisation currentOrganisation) {

        this.service = service;
        this.currentOrganisation = currentOrganisation;
    }

    @GetMapping
    public List<Skill> getAllSkills() {
        return service.getAllSkills();
    }

    @PostMapping
    public Skill createSkill(
            @RequestBody Skill skill,
            @RequestParam Long categoryId) {
        currentOrganisation.staffId();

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
        currentOrganisation.staffId();
        service.deleteSkill(id);
    }
}
