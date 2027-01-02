package com.siase.task.service;

import com.siase.task.dtos.*;
import com.siase.task.enums.TaskStatus;
import org.springframework.data.domain.Page;

public interface ITaskService {
    TaskResponseDto getById(Long userId, Long id);
    TaskResponseDto updateTask(Long userId, Long id, TaskUpdateRequestDto task);
    void deleteTask(Long userId, Long id);
    TaskResponseDto assign(Long taskId, Long userId, AssignTaskRequestDto requestDto);
    TaskResponseDto updateStatus(Long userId, Long taskId, TaskStatusUpdateRequestDto requestDto);
}
