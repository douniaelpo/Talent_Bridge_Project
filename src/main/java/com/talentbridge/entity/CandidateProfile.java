package com.talentbridge.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "CANDIDATE_PROFILES")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandidateProfile {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "candidate_seq")
	@SequenceGenerator(name = "candidate_seq", sequenceName = "CANDIDATE_PROFILES_SEQ", allocationSize = 1)
	private Long id;
	@OneToOne(optional = false)
	@JoinColumn(name = "user_id", unique = true)
	private Utilisateur utilisateur;
	@ManyToOne(optional = false)
	@JoinColumn(name = "organization_id")
	private Organisation organisation;
	private String telephone;
	private String localisation;
	@Column(name = "professional_title")
	private String titreProfessionnel;
	@Column(length = 2000)
	private String resume;
	@Column(name = "dateCreation")
	private LocalDateTime dateCreation = LocalDateTime.now();
}
