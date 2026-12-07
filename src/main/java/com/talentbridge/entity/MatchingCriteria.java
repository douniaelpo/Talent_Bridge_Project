package com.talentbridge.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "MATCHING_CRITERIA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchingCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organisation_id", nullable = false)
    private Long organizationId;

    @Column(nullable = false)
    private String name;

    private Integer currentVersionNumber = 1;

}
