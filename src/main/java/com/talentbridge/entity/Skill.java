package com.talentbridge.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.talentbridge.enums.SkillType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "SKILLS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkillType type;

    // JsonIgnoreProperties : a LAZY relation is a Hibernate proxy, Jackson cannot serialize its internal fields
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CATEGORY_ID", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private SkillCategory category;

}
