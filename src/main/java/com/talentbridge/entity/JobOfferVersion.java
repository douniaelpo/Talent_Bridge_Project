package com.talentbridge.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.talentbridge.enums.ContractType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "JOB_OFFER_VERSIONS",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"OFFER_ID", "VERSION_NUMBER"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobOfferVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "OFFER_ID", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JobOffer offer;

    @Column(name = "VERSION_NUMBER", nullable = false)
    private Integer versionNumber;

    @Column(nullable = false)
    private String title;

    @Column(length = 3000)
    private String description;

    @Column(length = 3000)
    private String missions;

    private Integer minExperienceYears;

    private String location;

    @Enumerated(EnumType.STRING)
    private ContractType contractType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CRITERIA_VERSION_ID")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private MatchingCriteriaVersion criteriaVersion;

    private LocalDateTime createdAt = LocalDateTime.now();

}