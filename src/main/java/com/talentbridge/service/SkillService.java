package com.talentbridge.service;


import com.talentbridge.entity.Skill;
import com.talentbridge.entity.SkillCategory;
import com.talentbridge.repository.SkillRepository;
import com.talentbridge.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final SkillCategoryService categoryService;

    public SkillService(
            SkillRepository skillRepository,
            SkillCategoryService categoryService) {

        this.skillRepository = skillRepository;
        this.categoryService = categoryService;
    }

    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    public Skill createSkill(Skill skill, Long categoryId) {

        SkillCategory category =
                categoryService.getCategoryById(categoryId);

        if (skillRepository.findByNameIgnoreCase(
                skill.getName()).isPresent()) {

            throw new IllegalArgumentException(
                    "Skill already exists"
            );
        }

        skill.setCategory(category);

        return skillRepository.save(skill);
    }

    public Skill getSkillById(Long id) {

        return skillRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Skill not found")
                );
    }

    public List<Skill> getSkillsByCategory(Long categoryId) {
        return skillRepository.findByCategoryId(categoryId);
    }

    public void deleteSkill(Long id) {

        Skill skill = getSkillById(id);

        skillRepository.delete(skill);
    }
}