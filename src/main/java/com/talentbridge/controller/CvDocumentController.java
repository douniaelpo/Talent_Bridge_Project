package com.talentbridge.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.talentbridge.entity.CvDocument;
import com.talentbridge.service.DocumentCVService;

@RestController
@RequestMapping("/talentbridge/cv-documents")
public class CvDocumentController {
    private final DocumentCVService service;

    public CvDocumentController(DocumentCVService service) {
        this.service = service;
    }

    @GetMapping
    public List<CvDocument> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CvDocument findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public CvDocument save(@RequestBody CvDocument object) {
        return service.save(object);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
