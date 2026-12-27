package com.talentbridge.repository;

import com.talentbridge.entity.Skill;
import com.talentbridge.enums.SkillType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRepository
        extends JpaRepository<Skill, Long> {

    List<Skill> findByType(SkillType type);

    List<Skill> findByCategoryId(Long categoryId);

    boolean existsByCategoryId(Long categoryId);

    Optional<Skill> findByNameIgnoreCase(String name);

}
