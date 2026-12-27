
package com.talentbridge.entity;

import java.time.LocalDate;

import com.talentbridge.entity.CandidateProfile;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "EXPERIENCES")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Experience {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "experience_seq")
    @SequenceGenerator(
        name = "experience_seq",
        sequenceName = "EXPERIENCE_SEQ",
        allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_profile_id", nullable = false)
    @JsonIgnore
    private CandidateProfile candidateProfile;

    @Column(nullable = false, length = 150)
    private String entreprise;

    @Column(nullable = false, length = 150)
    private String poste;

    @Column(length = 1000)
    private String description;

    @Column(name = "date_debut", nullable = false)
    private LocalDate datedebut;

    @Column(name = "date_fin")
    private LocalDate datefin;

    @Builder.Default
    @Column(name = "current_position", nullable = false)
    private boolean currentPosition = false;
}
