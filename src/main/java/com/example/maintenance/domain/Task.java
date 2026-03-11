package com.example.maintenance.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Entity
@Table(name = "task", indexes = { @Index(name = "idx_task_code", columnList = "taskCode", unique = true),
		@Index(name = "idx_task_status", columnList = "status"),
		@Index(name = "idx_task_assignee", columnList = "assignee_id"),
		@Index(name = "idx_task_reporter", columnList = "reporter_id") })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, unique = true, length = 20)
	private String taskCode;
	@Column(nullable = false, length = 120)
	private String title;
	@Column(columnDefinition = "text")
	private String description;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Priority priority;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TaskStatus status;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "reporter_id")
	private AppUser reporter;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "assignee_id")
	private AppUser assignee;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "approver_id")
	private AppUser approver;
	@CreationTimestamp
	private Instant createdAt;
}
