package com.talentbridge.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.talentbridge.entity.CandidateLanguage;
import com.talentbridge.service.LangueCandidatService;

@RestController
@RequestMapping("/talentbridge/candidate-languages")
public class LangueCandidatController {
    private final LangueCandidatService service;

    public LangueCandidatController(LangueCandidatService service) {
        this.service = service;
    }

    @GetMapping
    public List<CandidateLanguage> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CandidateLanguage findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public CandidateLanguage save(@RequestBody CandidateLanguage object) {
        return service.save(object);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
