package com.talentbridge.controller;

import com.talentbridge.service.UtilisateurConnecte;
import com.talentbridge.entity.SkillCategory;
import com.talentbridge.service.SkillCategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.talentbridge.enums.RoleType.*;

@RestController
@RequestMapping("/talentbridge/skillCategories")
public class SkillCategoryController {

    private final SkillCategoryService service;
    private final UtilisateurConnecte utilisateurConnecte;

    public SkillCategoryController(
            SkillCategoryService service,
            UtilisateurConnecte utilisateurConnecte) {

        this.service = service;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping
    public List<SkillCategory> getAllCategories() {
        return service.getAllCategories();
    }

    @PostMapping
    public SkillCategory createCategory(
            @RequestBody SkillCategory category) {
        utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, PLATFORM_ADMIN);
        return service.createCategory(category);
    }

    @GetMapping("/{id}")
    public SkillCategory getCategory(@PathVariable Long id) {
        return service.getCategoryById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteCategory(@PathVariable Long id) {
        utilisateurConnecte.getAppartenance(RECRUITER, COMPANY_MANAGER, PLATFORM_ADMIN);
        service.deleteCategory(id);
    }
}
