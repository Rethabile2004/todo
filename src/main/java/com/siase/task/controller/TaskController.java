package com.siase.task.controller;

import com.siase.task.dtos.*;
import com.siase.task.enums.TaskStatus;
import com.siase.task.service.ITaskService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tasks")
public class TaskController {
    private final ITaskService service;

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDto>getById(@AuthenticationPrincipal Jwt jwt, @PathVariable @Positive Long id){
        return ResponseEntity.ok(service.getById(mapFromJwtToLong(jwt), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDto>update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id, @Valid @RequestBody TaskUpdateRequestDto task) {
        TaskResponseDto newTask = service.updateTask(mapFromJwtToLong(jwt), id, task);
        return ResponseEntity.ok(newTask);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<TaskResponseDto>delete(@AuthenticationPrincipal Jwt jwt, @PathVariable @Positive Long id){
        service.deleteTask(mapFromJwtToLong(jwt), id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{id}/assignee")
    public ResponseEntity<TaskResponseDto> assign(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable @Positive Long id,
            @RequestBody @Valid AssignTaskRequestDto requestDto
    ) {
        return ResponseEntity.ok(service.assign(id, mapFromJwtToLong(jwt), requestDto));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponseDto> updateStatus(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable @Positive Long id,
            @RequestBody @Valid TaskStatusUpdateRequestDto requestDto
            ){
        return ResponseEntity.ok(service.updateStatus(mapFromJwtToLong(jwt),id,requestDto));
    }
    private Long mapFromJwtToLong(Jwt jwt){
        return Long.valueOf(jwt.getSubject());
    }
}
