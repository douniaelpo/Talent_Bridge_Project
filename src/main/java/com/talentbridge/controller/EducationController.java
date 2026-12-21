package com.talentbridge.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.talentbridge.entity.Education;
import com.talentbridge.service.EducationService;

@RestController
@RequestMapping("/talentbridge/educations")
public class EducationController {
    private final EducationService service;

    public EducationController(EducationService service) {
        this.service = service;
    }

    @GetMapping
    public List<Education> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Education findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public Education save(@RequestBody Education object) {
        return service.save(object);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
