package com.talentbridge.controller;


import com.talentbridge.dto.RequiredCompetencyRequest;
import com.talentbridge.entity.RequiredCompetency;
import com.talentbridge.service.RequiredCompetencyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talentbridge/offerVersions")
@CrossOrigin(origins = "http://localhost:3000")
public class RequiredCompetencyController {
    private final RequiredCompetencyService service;
    public RequiredCompetencyController(RequiredCompetencyService service){
        this.service = service;
    }
    @PostMapping("/{versionId}/competencies")
    public RequiredCompetency addCompetency(
            //@PathVariable pulls a value out of the URL path and hands it to your method parameter.
            @PathVariable Long versionId,
            // @RequestBody tells Spring: "take the JSON in the body of the HTTP request and turn it into this Java object."
            // @Valid tells Spring: "before you run this controller method, check the incoming object against the validation rules declared on it."
            @Valid @RequestBody RequiredCompetencyRequest request) {
          return service.addCompetency(versionId , request);
    }

    @GetMapping("/{versionId}/competencies")
    public List<RequiredCompetency> getCompetencies(
            @PathVariable Long versionId) {
        return service.getCompetencies(versionId);
    }

}
