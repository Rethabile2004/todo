package com.siase.task.dtos;

import com.siase.task.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateRequestDto(
        @NotNull
        TaskStatus status
) {
}
