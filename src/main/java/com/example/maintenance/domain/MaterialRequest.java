package com.example.maintenance.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "material_request")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialRequest {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(optional = false)
	@JoinColumn(name = "task_id")
	private Task task;
	@Column(columnDefinition = "text", nullable = false)
	private String itemsJson;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private RequestStatus status;
	@ManyToOne
	@JoinColumn(name = "requested_by")
	private AppUser requestedBy;
	@ManyToOne
	@JoinColumn(name = "approved_by")
	private AppUser approvedBy;

	public enum RequestStatus {
		REQUESTED, APPROVED, REJECTED
	}
}
