package com.talentbridge.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "MATCHING_CRITERIA_VERSIONS",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "CRITERIA_ID", // no two rows of this table should have the same combination of criteria_id and version_number
                                "VERSION_NUMBER"
                        }
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchingCriteriaVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // many matching criteria version --> one matching criteria
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CRITERIA_ID", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private MatchingCriteria criteria;

    @Column(name = "VERSION_NUMBER", nullable = false)
    private Integer versionNumber;

    @Column(nullable = false)
    private Double mandatorySkillMultiplier = 1.0;

    @Column(nullable = false)
    private Double optionalSkillMultiplier = 1.0;

    private LocalDateTime createdAt = LocalDateTime.now();
}
