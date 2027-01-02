package com.siase.task.dtos;

import com.siase.task.enums.TaskStatus;

public record TaskResponseDto(Long id, String title, String description, TaskStatus status, Long assigneeId) {

}
