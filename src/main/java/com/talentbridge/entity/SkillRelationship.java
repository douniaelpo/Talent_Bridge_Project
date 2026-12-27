package com.talentbridge.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.talentbridge.enums.RelationshipType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "SKILL_RELATIONSHIPS",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"SOURCE_SKILL_ID", "TARGET_SKILL_ID", "RELATIONSHIP_TYPE"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SkillRelationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SOURCE_SKILL_ID", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Skill sourceSkill;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TARGET_SKILL_ID", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Skill targetSkill;

    @Enumerated(EnumType.STRING)
    @Column(name = "RELATIONSHIP_TYPE", nullable = false)
    private RelationshipType relationshipType;

}
