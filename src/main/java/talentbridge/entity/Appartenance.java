package talentbridge.entity;

import com.talentbridge.entity.Organisation;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Appartenanace", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "organization_id" }))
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
	@ManyToOne(optional = false)
	@JoinColumn(name = "organization_id")
	private Organisation organisation;
	@ManyToOne(optional = false)
	@JoinColumn(name = "role_id")
	private Role role;
	private boolean active = true;
	@Column(name = "dateCreation")
	private LocalDateTime dateCreation = LocalDateTime.now();
}
