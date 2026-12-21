
package com.talentbridge.entity;

import java.time.LocalDate;

import com.talentbridge.entity.CandidateProfile;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "EDUCATIONS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Education {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "education_seq")
    @SequenceGenerator(
        name = "education_seq",
        sequenceName = "EDUCATION_SEQ",
        allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_profile_id", nullable = false)
    @JsonIgnore
    private CandidateProfile candidateProfile;

    @Column(nullable = false, length = 150)
    private String etablissement;

    @Column(nullable = false, length = 150)
    private String diplome;

    @Column(length = 150)
    private String domaineEtudes;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(length = 1000)
    private String description;
}
