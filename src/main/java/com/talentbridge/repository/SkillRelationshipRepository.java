package com.talentbridge.repository;

import com.talentbridge.entity.SkillRelationship;
import com.talentbridge.enums.RelationshipType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillRelationshipRepository
        extends JpaRepository<SkillRelationship, Long> {

    List<SkillRelationship> findBySourceSkillId(Long skillId);

    List<SkillRelationship> findByTargetSkillId(Long skillId);

    boolean existsBySourceSkillIdAndTargetSkillIdAndRelationshipType(
            Long sourceSkillId,
            Long targetSkillId,
            RelationshipType relationshipType
    );

}
