package com.talentbridge.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "MATCHING_RESULTS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchingResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organisation_id", nullable = false)
    private Long organizationId;

    @Column(name = "CANDIDATE_ID", nullable = false)
    private Long candidateId;

    @ManyToOne(fetch = FetchType.LAZY) // many matching results to one job offer version
    @JoinColumn(name = "OFFER_VERSION_ID", nullable = false) // foreign key
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JobOfferVersion offerVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CRITERIA_VERSION_ID", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private MatchingCriteriaVersion criteriaVersion;

    @Column(name = "TOTAL_SCORE", nullable = false)
    private Double totalScore;

    @Column(nullable = false)
    private Boolean missingMandatorySkills;

    @Column(length = 4000)
    private String candidateSnapshot; // Keeps a copy of relevant candidate information at evaluation time.

    @Column(length = 4000)
    private String breakdown; // One line per required competency : explains the score

    private LocalDateTime calculatedAt = LocalDateTime.now();

}
