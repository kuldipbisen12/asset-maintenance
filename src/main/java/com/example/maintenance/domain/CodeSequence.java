package com.example.maintenance.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "code_sequence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeSequence {
	@Id
	private String name;
	@Column(nullable = false)
	private Long nextVal;
}
