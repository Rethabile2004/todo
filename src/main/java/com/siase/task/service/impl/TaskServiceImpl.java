package com.siase.task.service.impl;

import com.siase.task.dtos.AssignTaskRequestDto;
import com.siase.task.dtos.TaskResponseDto;
import com.siase.task.dtos.TaskStatusUpdateRequestDto;
import com.siase.task.dtos.TaskUpdateRequestDto;
import com.siase.task.entity.ProjectMember;
import com.siase.task.entity.Task;
import com.siase.task.enums.ProjectRole;
import com.siase.task.enums.TaskStatus;
import com.siase.task.repository.ProjectMemberRepository;
import com.siase.task.repository.TaskRepository;
import com.siase.task.repository.UserRepository;
import com.siase.task.service.IProjectAccessService;
import com.siase.task.service.ITaskService;
import com.siase.task.shared.exception.TaskNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskServiceImpl implements ITaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final IProjectAccessService accessService;
    private final ProjectMemberRepository projectMemberRepository;
    @Override
    public TaskResponseDto getById(Long userId, Long id) {
        Task task = findTask(id);
        membership(task,userId);
        return mapToDto(task);
    }

    @Transactional
    @Override
    public TaskResponseDto updateTask(Long userId, Long id, TaskUpdateRequestDto requestDto) {
        Task existing = findTask(id);
        ProjectMember member = membership(existing, userId);
        boolean isOwner = member.getRole()==ProjectRole.OWNER;
        boolean isAssignee = existing.getAssignee()!=null&& existing.getAssignee().getId().equals(userId);
        if (!(isOwner || isAssignee)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only an OWNER or an assignee can perform this action");
        }

        existing.setTitle(requestDto.title());
        existing.setDescription(requestDto.description());
        existing.setStatus(requestDto.status());
        return mapToDto(taskRepository.save(existing));


    }
    @Override
    @Transactional
    public void deleteTask(Long userId, Long id) {
        Task task = findTask(id);
        if(membership(task,userId).getRole()==ProjectRole.OWNER){
            taskRepository.delete(task);
        }else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the OWNER of this task can delete it");

        }
    }

    @Override
    @Transactional
    public TaskResponseDto assign(Long taskId, Long userId, AssignTaskRequestDto requestDto) {
        Task task = findTask(taskId);

        ProjectMember requester = membership(task, userId);
        if (requester.getRole() != ProjectRole.OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the OWNER can perform this action");
        }

        ProjectMember assigneeMember = projectMemberRepository
                .findByProjectIdAndUserId(task.getProject().getId(), requestDto.userId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "User " + requestDto.userId() + " is not a member of this project"
                ));

        task.setAssignee(assigneeMember.getUser());
        return mapToDto(taskRepository.save(task));
    }

    @Transactional
    @Override
    public TaskResponseDto updateStatus(Long userId, Long taskId, TaskStatusUpdateRequestDto requestDto) {
        Task task = findTask(taskId);
        boolean isOwner = membership(task, userId).getRole() == ProjectRole.OWNER;
        boolean isAssignee = task.getAssignee() != null
                && task.getAssignee().getId().equals(userId);

        if (!isOwner && !isAssignee) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the owner or assignee can change the status");
        }
        task.setStatus(requestDto.status());
        return mapToDto(task);
    }

    private TaskResponseDto mapToDto(Task task){
        return new TaskResponseDto(task.getId(), task.getTitle(), task.getDescription(), task.getStatus(), task.getAssignee() == null ? null : task.getAssignee().getId());
    }
    private Task findTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
    }

    private ProjectMember membership(Task task, Long userId) {
        return projectMemberRepository
                .findByProjectIdAndUserId(task.getProject().getId(), userId)
                .orElseThrow(() -> new TaskNotFoundException(task.getId()));
    }
}
