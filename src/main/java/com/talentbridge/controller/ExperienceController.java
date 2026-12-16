package com.talentbridge.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.talentbridge.entity.Experience;
import com.talentbridge.service.ExperienceService;

@RestController
@RequestMapping("/talentbridge/experiences")
public class ExperienceController {
    private final ExperienceService service;

    public ExperienceController(ExperienceService service) {
        this.service = service;
    }

    @GetMapping
    public List<Experience> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Experience findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public Experience save(@RequestBody Experience object) {
        return service.save(object);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
