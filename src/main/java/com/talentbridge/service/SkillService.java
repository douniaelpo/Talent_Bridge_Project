package com.talentbridge.service;

import com.talentbridge.repository.RequiredCompetencyRepository;
import com.talentbridge.repository.SkillRelationshipRepository;
import com.talentbridge.exception.BusinessRuleException;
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
    private final SkillRelationshipRepository relationshipRepository;
    private final RequiredCompetencyRepository competencyRepository;
    private final CompetenceCandidatService candidateSkillService;

    public SkillService(
            SkillRepository skillRepository,
            SkillCategoryService categoryService,
            SkillRelationshipRepository relationshipRepository,
            RequiredCompetencyRepository competencyRepository,
            CompetenceCandidatService candidateSkillService) {

        this.skillRepository = skillRepository;
        this.categoryService = categoryService;
        this.relationshipRepository = relationshipRepository;
        this.competencyRepository = competencyRepository;
        this.candidateSkillService = candidateSkillService;
    }

    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    public Skill createSkill(Skill skill, Long categoryId) {

        if (skill.getName() == null || skill.getName().isBlank() || skill.getType() == null) {
            throw new BusinessRuleException("Skill name and type are required");
        }

        skill.setId(null);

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

        if (relationshipRepository.existsBySourceSkillIdOrTargetSkillId(id, id)
                || competencyRepository.existsBySkillId(id)
                || !candidateSkillService.findByCompetenceId(id).isEmpty()) {
            throw new BusinessRuleException("This skill is in use and cannot be deleted");
        }

        skillRepository.delete(skill);
    }
}
