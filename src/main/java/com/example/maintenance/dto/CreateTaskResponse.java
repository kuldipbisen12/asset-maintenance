package com.example.maintenance.dto; import com.example.maintenance.domain.TaskStatus; public record CreateTaskResponse(String taskCode, TaskStatus status) { }
