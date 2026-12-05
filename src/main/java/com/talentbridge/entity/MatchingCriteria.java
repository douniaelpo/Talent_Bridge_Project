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
    private long id;

    @Column(name="organisation_id", nullable = false)
    private long organizationId;

    @Column(nullable = false ) // doesnt need a name bc it matches
    private String name;

    private Integer currentVersion = 1;







}
