
package com.talentbridge.talentbridge.entity;

import com.talentbridge.talentbridge.enums.WorkflowStageType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(
        name = "WORKFLOW_STAGES",
        uniqueConstraints = { @UniqueConstraint( columnNames = {"workflow_id", "ordre"})   }
)
public class WorkflowStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private OrganisationWorkflow workflow;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(name = "stage_type", nullable = false)
    private WorkflowStageType stageType;

    @Column(name = "ordre", nullable = false)
    private Integer ordre;
}
