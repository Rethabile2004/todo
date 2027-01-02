package com.siase.task.controller;

import com.siase.task.dtos.*;
import com.siase.task.enums.TaskStatus;
import com.siase.task.service.IProjectAccessService;
import com.siase.task.service.IProjectService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/projects")
public class ProjectController {
    private final IProjectService projectService;

    @GetMapping
    public ResponseEntity<Page<ProjectResponseDto>> getAll(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
            ) {
        Page<ProjectResponseDto> projects = projectService.getAllProjects(mapFromJwtToLong(jwt), pageNumber, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(projects);
    }
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> getById(@AuthenticationPrincipal Jwt jwt,@PathVariable @Positive Long id){
        return ResponseEntity.ok(projectService.getProjectById(id, mapFromJwtToLong(jwt)));
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDto> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProjectCreateRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(requestDto, mapFromJwtToLong(jwt)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable @Positive Long id) {
        projectService.deleteProject(id,mapFromJwtToLong(jwt));
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> update(@AuthenticationPrincipal Jwt jwt,@Positive @PathVariable Long id,@Valid @RequestBody ProjectUpdateRequestDto requestDto){
        return ResponseEntity.ok(projectService.updateProject(id,mapFromJwtToLong(jwt),requestDto));
    }

    @PostMapping("/{projectId}/tasks")
    public ResponseEntity<TaskResponseDto>create(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable @Positive Long projectId,
            @Valid @RequestBody TaskCreateRequestDto task
    ){
        TaskResponseDto newTask = projectService.createTaskForProject(projectId,mapFromJwtToLong(jwt), task);
        return new ResponseEntity<>(newTask, HttpStatus.CREATED);
    }
    @PostMapping("/{projectId}/members")
    public ResponseEntity<MemberResponseDto>addMember(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable @Positive Long projectId,
             @Valid@RequestBody AddMemberRequestDto requestDto
    ){
        return ResponseEntity.status(HttpStatus.CREATED).body(
                projectService.addMember(mapFromJwtToLong(jwt), projectId, requestDto));
    }
    @DeleteMapping("/{projectId}/members/{userId}")
    public ResponseEntity<MemberResponseDto>removeMember(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable @Positive Long projectId,
            @PathVariable @Positive Long userId
    ){
        projectService.removeMember(mapFromJwtToLong(jwt),projectId,userId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @GetMapping("/{projectId}/members")
    public ResponseEntity<List<MemberResponseDto>> findByProjectId(
            @PathVariable @Positive Long projectId,
            @AuthenticationPrincipal Jwt jwt
    ){
        return ResponseEntity.ok(projectService.findByProjectId(projectId,mapFromJwtToLong(jwt)));
    }

    @GetMapping("/{projectId}/tasks")
    public ResponseEntity<Page<TaskResponseDto>>getProjectTasks(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable @Positive Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10")int pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ){
        return ResponseEntity.ok(projectService.getProjectTasks(projectId,mapFromJwtToLong(jwt),pageNumber,pageSize,sortBy,sortDir,status));
    }
    private Long mapFromJwtToLong(Jwt jwt){
        return Long.valueOf(jwt.getSubject());
    }
}
