package com.talentbridge.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "CANDIDATE_LANGUAGES")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateLanguage {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "candidate_language_seq"
    )
    @SequenceGenerator(
        name = "candidate_language_seq",
        sequenceName = "CANDIDATE_LANGUAGE_SEQ",
        allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_profile_id", nullable = false)
    @JsonIgnore
    private CandidateProfile candidateProfile;

    @Column(nullable = false, length = 100)
    private String langue;

    @Column(nullable = false, length = 50)
    private String niveau;
}