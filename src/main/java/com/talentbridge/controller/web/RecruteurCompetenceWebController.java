package com.talentbridge.controller.web;

import com.talentbridge.dto.SkillRelationshipRequest;
import com.talentbridge.entity.Skill;
import com.talentbridge.entity.SkillCategory;
import com.talentbridge.enums.RelationshipType;
import com.talentbridge.enums.SkillType;
import com.talentbridge.service.SkillCategoryService;
import com.talentbridge.service.SkillRelationshipService;
import com.talentbridge.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recruteur/competences")
public class RecruteurCompetenceWebController {

    private final SkillService skillService;
    private final SkillCategoryService categoryService;
    private final SkillRelationshipService relationService;



    @GetMapping
    public String liste(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("skills", skillService.getAllSkills());
        model.addAttribute("types", SkillType.values());
        model.addAttribute("categorie", new SkillCategory());
        model.addAttribute("skill", new Skill());
        model.addAttribute("relations", relationService.getAllRelationships());
        model.addAttribute("typesRelation", RelationshipType.values());
        model.addAttribute("relation", new SkillRelationshipRequest());
        return "recruteur/competences";
    }



    @PostMapping("/categories")
    public String ajouterCategorie(@ModelAttribute("categorie") SkillCategory categorie, RedirectAttributes redirect) {
        try {
            categoryService.createCategory(categorie);
            redirect.addFlashAttribute("message", "Categorie ajoutee.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/competences";
    }



    @PostMapping("/skills")
    public String ajouterSkill(@ModelAttribute("skill") Skill skill, @RequestParam Long categoryId,
                               RedirectAttributes redirect) {
        try {
            skillService.createSkill(skill, categoryId);
            redirect.addFlashAttribute("message", "Competence ajoutee.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/competences";
    }



    @PostMapping("/skills/{id}/supprimer")
    public String supprimerSkill(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            skillService.deleteSkill(id);
            redirect.addFlashAttribute("message", "Competence supprimee.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/competences";
    }



    @PostMapping("/relations")
    public String ajouterRelation(@ModelAttribute("relation") SkillRelationshipRequest relation, RedirectAttributes redirect) {
        try {
            relationService.createRelationship(relation);
            redirect.addFlashAttribute("message", "Relation ajoutee.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/competences";
    }



    @PostMapping("/relations/{id}/supprimer")
    public String supprimerRelation(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            relationService.deleteRelationship(id);
            redirect.addFlashAttribute("message", "Relation supprimee.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/recruteur/competences";
    }
}
