package com.talentbridge.service;

import com.talentbridge.repository.SkillRepository;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.entity.SkillCategory;
import com.talentbridge.repository.SkillCategoryRepository;
import com.talentbridge.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillCategoryService {

    private final SkillCategoryRepository repository;
    private final SkillRepository skillRepository;

    public SkillCategoryService(
            SkillCategoryRepository repository,
            SkillRepository skillRepository) {

        this.repository = repository;
        this.skillRepository = skillRepository;
    }

    public List<SkillCategory> getAllCategories() {
        return repository.findAll();
    }

    public SkillCategory createCategory(SkillCategory category) {

        if (category.getName() == null || category.getName().isBlank()) {
            throw new BusinessRuleException("Category name is required");
        }

        category.setId(null);

        if (repository.findByNameIgnoreCase(category.getName()).isPresent()) {
            throw new IllegalArgumentException(
                "Category already exists"
            );
        }

        return repository.save(category);
    }

    public SkillCategory getCategoryById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Category not found")
                );
    }

    public void deleteCategory(Long id) {

        SkillCategory category = getCategoryById(id);

        if (skillRepository.existsByCategoryId(id)) {
            throw new BusinessRuleException("This category still contains skills");
        }

        repository.delete(category);
    }
}
