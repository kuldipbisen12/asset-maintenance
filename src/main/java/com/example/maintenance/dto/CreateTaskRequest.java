package com.example.maintenance.dto;

import com.example.maintenance.domain.Priority;
import jakarta.validation.constraints.*;
public record CreateTaskRequest(
		@NotBlank String title,String description,@NotNull Priority priority){}
