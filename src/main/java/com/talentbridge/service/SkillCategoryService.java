package com.talentbridge.service;


import com.talentbridge.entity.SkillCategory;
import com.talentbridge.repository.SkillCategoryRepository;
import com.talentbridge.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillCategoryService {

    private final SkillCategoryRepository repository;

    public SkillCategoryService(SkillCategoryRepository repository) {
        this.repository = repository;
    }

    public List<SkillCategory> getAllCategories() {
        return repository.findAll();
    }

    public SkillCategory createCategory(SkillCategory category) {

        if (repository.findByName(category.getName()).isPresent()) {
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

        repository.delete(category);
    }
}