package com.talentbridge.service;

import com.talentbridge.dto.SkillRelationshipRequest;
import com.talentbridge.entity.Skill;
import com.talentbridge.entity.SkillRelationship;
import com.talentbridge.exception.BusinessRuleException;
import com.talentbridge.exception.ResourceNotFoundException;
import com.talentbridge.repository.SkillRelationshipRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SkillRelationshipService {

    private final SkillRelationshipRepository repository;
    private final SkillService skillService;

    public SkillRelationshipService(
            SkillRelationshipRepository repository,
            SkillService skillService) {

        this.repository = repository;
        this.skillService = skillService;
    }

    public SkillRelationship createRelationship(SkillRelationshipRequest request) {

        if (request.getSourceSkillId().equals(request.getTargetSkillId())) {
            throw new BusinessRuleException(
                    "A skill cannot be related to itself"
            );
        }

        Skill source = skillService.getSkillById(request.getSourceSkillId());
        Skill target = skillService.getSkillById(request.getTargetSkillId());

        if (repository.existsBySourceSkillIdAndTargetSkillIdAndRelationshipType(
                source.getId(), target.getId(), request.getRelationshipType())) {

            throw new BusinessRuleException(
                    "Relationship already exists"
            );
        }

        SkillRelationship relationship = new SkillRelationship();

        relationship.setSourceSkill(source);
        relationship.setTargetSkill(target);
        relationship.setRelationshipType(request.getRelationshipType());

        return repository.save(relationship);
    }

    public List<SkillRelationship> getAllRelationships() {
        return repository.findAll();
    }

    public List<SkillRelationship> getRelationshipsOfSkill(Long skillId) {

        List<SkillRelationship> result =
                new ArrayList<>(repository.findBySourceSkillId(skillId));

        result.addAll(repository.findByTargetSkillId(skillId));

        return result;
    }

    public void deleteRelationship(Long id) {

        SkillRelationship relationship = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Relationship not found")
                );

        repository.delete(relationship);
    }
}
