package com.talentbridge.entity;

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

    @ManyToOne(fetch = FetchType.LAZY)     // dont load the related objects from the db until the code uses it , there is also eager : load immediately with the parent every time
    @JoinColumn(name = "CRITERIA_ID", nullable = false)
    private MatchingCriteria criteria;

    // many matching criteria version --> one matching criteria
    @Column(name = "VERSION_NUMBER", nullable=false)
    private Integer versionNumber;

    @Column(nullable=false)
    private Double mendatorySkilMultiplier = 1.0;

    @Column(nullable = false)
    private Double optionalSkillMultiplier = 1.0;

    private LocalDateTime createdAt = LocalDateTime.now();
}