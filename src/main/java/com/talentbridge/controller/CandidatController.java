package com.talentbridge.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.talentbridge.entity.CandidateProfile;
import com.talentbridge.service.CandidateService;

@RestController
@RequestMapping("/talentbridge/candidates")
public class CandidatController {
    private final CandidateService candidateService;

    public CandidatController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping
    public List<CandidateProfile> findAll() {
        return candidateService.findAll();
    }

    @GetMapping("/{id}")
    public CandidateProfile findById(@PathVariable Long id) {
        return candidateService.findById(id);
    }

    @PostMapping
    public CandidateProfile save(@RequestBody CandidateProfile profile) {
        return candidateService.save(profile);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        candidateService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
