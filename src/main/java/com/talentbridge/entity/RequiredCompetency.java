package com.talentbridge.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.talentbridge.enums.ProficiencyLevel;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "REQUIRED_COMPETENCIES",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"OFFER_VERSION_ID", "SKILL_ID"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequiredCompetency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "OFFER_VERSION_ID",
            nullable = false
    )
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JobOfferVersion offerVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SKILL_ID", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProficiencyLevel expectedLevel;

    @Column(nullable = false)
    private boolean mandatory;

    @Column(nullable = false)
    private Double weight;

}