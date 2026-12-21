package com.talentbridge.controller;

import com.talentbridge.service.CurrentOrganisation;
import com.talentbridge.entity.SkillCategory;
import com.talentbridge.service.SkillCategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talentbridge/skillCategories")
@CrossOrigin(origins = "http://localhost:3000")
public class SkillCategoryController {

    private final SkillCategoryService service;
    private final CurrentOrganisation currentOrganisation;

    public SkillCategoryController(
            SkillCategoryService service,
            CurrentOrganisation currentOrganisation) {

        this.service = service;
        this.currentOrganisation = currentOrganisation;
    }

    @GetMapping
    public List<SkillCategory> getAllCategories() {
        return service.getAllCategories();
    }

    @PostMapping
    public SkillCategory createCategory(
            @RequestBody SkillCategory category) {
        currentOrganisation.staffId();
        return service.createCategory(category);
    }

    @GetMapping("/{id}")
    public SkillCategory getCategory(@PathVariable Long id) {
        return service.getCategoryById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteCategory(@PathVariable Long id) {
        currentOrganisation.staffId();
        service.deleteCategory(id);
    }
}
