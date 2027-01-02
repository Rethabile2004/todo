package com.siase.task.service;

import com.siase.task.dtos.*;
import com.siase.task.enums.TaskStatus;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IProjectService {
    Page<ProjectResponseDto> getAllProjects(Long ownerId,int pageNumber,int pageSize, String sortBy,String sortDir);
    TaskResponseDto createTaskForProject(Long project_id, Long ownerId, TaskCreateRequestDto requestDto);
    Page<TaskResponseDto> getProjectTasks(Long projectId, Long ownerId, int pageNumber, int pageSize, String sortBy, String sortDir, TaskStatus status);
    ProjectResponseDto getProjectById(Long id,Long ownerId);
    void deleteProject(Long id, Long ownerId);
    ProjectResponseDto updateProject(Long id, Long ownerId, ProjectUpdateRequestDto dto);
    ProjectResponseDto createProject(ProjectCreateRequestDto createRequestDto,Long ownerId);
    MemberResponseDto addMember(Long userId,Long projectId,AddMemberRequestDto requestDto);
    void removeMember(Long ownerId,Long projectId,Long userId);
    List<MemberResponseDto> findByProjectId(Long projectId, Long userId);
}
