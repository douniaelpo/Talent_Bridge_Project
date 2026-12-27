package com.talentbridge.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.talentbridge.enums.ProficiencyLevel;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "CANDIDATE_SKILLS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateCompetences {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "candidate_skill_seq")
    @SequenceGenerator(
        name = "candidate_skill_seq",
        sequenceName = "CANDIDATE_SKILL_SEQ",
        allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_profile_id", nullable = false)
    @JsonIgnore
    private CandidateProfile candidateProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competences_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Skill competence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ProficiencyLevel niveau;

    @Column(name = "annee_experience")
    private Integer anneeExperience;
}
