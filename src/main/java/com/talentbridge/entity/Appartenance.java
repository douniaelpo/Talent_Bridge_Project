package com.talentbridge.entity;

import jakarta.persistence.*;
import lombok.*;
import com.talentbridge.enums.RoleType;
import java.time.LocalDateTime;

@Entity
@Table(name = "APPARTENANCES", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "organization_id" }))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Appartenance {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "membership_seq")
	@SequenceGenerator(name = "membership_seq", sequenceName = "MEMBERSHIPS_SEQ", allocationSize = 1)
	private Long id;
	@ManyToOne(optional = false)
	@JoinColumn(name = "user_id")
	private Utilisateur utilisateur;
	@ManyToOne
	@JoinColumn(name = "organization_id")
	private Organisation organisation;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private RoleType role;
	private boolean active = true;
	@Column(name = "dateCreation")
	private LocalDateTime dateCreation = LocalDateTime.now();
}
