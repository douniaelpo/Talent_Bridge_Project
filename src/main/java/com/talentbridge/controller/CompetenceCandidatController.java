package com.talentbridge.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.talentbridge.entity.CandidateCompetences;
import com.talentbridge.service.CompetenceCandidatService;

@RestController
@RequestMapping("/talentbridge/candidate-skills")
public class CompetenceCandidatController {
    private final CompetenceCandidatService service;

    public CompetenceCandidatController(CompetenceCandidatService service) {
        this.service = service;
    }

    @GetMapping
    public List<CandidateCompetences> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CandidateCompetences findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public CandidateCompetences save(@RequestBody CandidateCompetences object) {
        return service.save(object);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
