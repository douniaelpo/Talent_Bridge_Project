package com.talentbridge.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "CANDIDATE_SKILL")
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
    private CandidateProfile candidateProfile;

    @Column(name = "competences_id", nullable = false)
    private Long competenceId;

    @Column(nullable = false, length = 50)
    private String niveau;

    @Column(name = "annee_experience")
    private Integer anneeExperience;
}
