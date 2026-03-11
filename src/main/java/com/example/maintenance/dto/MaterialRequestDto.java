package com.example.maintenance.dto; import jakarta.validation.constraints.*; public record MaterialRequestDto(@NotBlank String itemsJson) { }
