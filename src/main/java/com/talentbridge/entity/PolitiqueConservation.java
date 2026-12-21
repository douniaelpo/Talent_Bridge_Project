package com.talentbridge.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "POLITIQUES_CONSERVATION")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolitiqueConservation {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "retention_policy_seq"
    )
    @SequenceGenerator(
            name = "retention_policy_seq",
            sequenceName = "RETENTION_POLICY_SEQ",
            allocationSize = 1
    )
    private Long id;

    @Column(nullable = false, length = 100)
    private String dataType;

    @Column(name = "dureeConservationMois", nullable = false)
    private Integer dureeConservationMois;

    @Builder.Default
    @Column(nullable = false)
    private boolean anonymizer = true;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    @Builder.Default
    @Column(name = "Date_creation", nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();
    @ManyToOne(optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organisation organisation;
}