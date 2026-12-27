
package com.talentbridge.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ORGANISATIONS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organisation {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "organisation_seq"
    )
    @SequenceGenerator(
        name = "organisation_seq",
        sequenceName = "ORGANISATION_SEQ",
        allocationSize = 1
    )
    private Long id;

    @Column(nullable = false, length = 150)
    private String nomEntreprise;

    @Column(unique = true, nullable = false, length = 100)
    private String code;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    @Builder.Default
    @Column(name = "Date_Creation", nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();
}
