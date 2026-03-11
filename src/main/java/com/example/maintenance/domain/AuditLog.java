package com.example.maintenance.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Entity
@Table(name = "audit_log", indexes = @Index(name = "idx_audit_task", columnList = "task_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(optional = false)
	@JoinColumn(name = "task_id")
	private Task task;
	private String actor;
	private String action;
	private String fromStatus;
	private String toStatus;
	@Column(columnDefinition = "text")
	private String notes;
	@CreationTimestamp
	private Instant timestamp;
}
