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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organisation_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Organisation organisation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CANDIDATE_ID", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private CandidateProfile candidat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "OFFER_VERSION_ID", nullable = false)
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
    private String candidateSnapshot;

    @Column(length = 4000)
    private String breakdown;

    private LocalDateTime calculatedAt = LocalDateTime.now();

}
