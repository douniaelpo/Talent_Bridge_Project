package com.talentbridge.controller;

import com.talentbridge.dto.SkillRelationshipRequest;
import com.talentbridge.entity.SkillRelationship;
import com.talentbridge.service.SkillRelationshipService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talentbridge/skillRelationships")
@CrossOrigin(origins = "http://localhost:3000")
public class SkillRelationshipController {

    private final SkillRelationshipService service;

    public SkillRelationshipController(SkillRelationshipService service) {
        this.service = service;
    }

    @PostMapping
    public SkillRelationship createRelationship(
            @Valid @RequestBody SkillRelationshipRequest request) {

        return service.createRelationship(request);
    }

    @GetMapping
    public List<SkillRelationship> getRelationshipsOfSkill(
            @RequestParam Long skillId) {

        return service.getRelationshipsOfSkill(skillId);
    }

    @DeleteMapping("/{id}")
    public void deleteRelationship(@PathVariable Long id) {
        service.deleteRelationship(id);
    }
}
