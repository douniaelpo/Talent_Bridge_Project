package com.talentbridge.config;

import com.talentbridge.entity.Skill;
import com.talentbridge.entity.SkillCategory;
import com.talentbridge.enums.SkillType;
import com.talentbridge.repository.SkillCategoryRepository;
import com.talentbridge.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Seed data of the skill catalogue : members 1 and 3 need these skill ids. Only runs when the catalogue is empty.
@Component
public class DataSeeder implements CommandLineRunner {

    private final SkillCategoryRepository categoryRepository;
    private final SkillRepository skillRepository;

    public DataSeeder(
            SkillCategoryRepository categoryRepository,
            SkillRepository skillRepository) {

        this.categoryRepository = categoryRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {

        if (categoryRepository.count() > 0) {
            return;
        }

        SkillCategory languages = category("Programming Languages", "Programming language competencies");
        SkillCategory tools = category("Frameworks and Tools", "Frameworks, libraries and tools");
        SkillCategory soft = category("Soft Skills", "Functional and behavioural competencies");
        SkillCategory spoken = category("Spoken Languages", "Language competencies");

        skill("Java", SkillType.TECHNICAL, languages);
        skill("Python", SkillType.TECHNICAL, languages);
        skill("JavaScript", SkillType.TECHNICAL, languages);
        skill("SQL", SkillType.TECHNICAL, languages);

        skill("Spring Boot", SkillType.TECHNICAL, tools);
        skill("React", SkillType.TECHNICAL, tools);
        skill("Git", SkillType.TECHNICAL, tools);
        skill("Docker", SkillType.TECHNICAL, tools);

        skill("Project Management", SkillType.FUNCTIONAL, soft);
        skill("Communication", SkillType.FUNCTIONAL, soft);
        skill("Teamwork", SkillType.FUNCTIONAL, soft);

        skill("English", SkillType.LANGUAGE, spoken);
        skill("French", SkillType.LANGUAGE, spoken);
        skill("Arabic", SkillType.LANGUAGE, spoken);
    }

    private SkillCategory category(String name, String description) {

        SkillCategory category = new SkillCategory();

        category.setName(name);
        category.setDescription(description);

        return categoryRepository.save(category);
    }

    private void skill(String name, SkillType type, SkillCategory category) {

        Skill skill = new Skill();

        skill.setName(name);
        skill.setType(type);
        skill.setCategory(category);

        skillRepository.save(skill);
    }
}
