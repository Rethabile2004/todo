package com.siase.task.service.impl;

import com.siase.task.dtos.*;
import com.siase.task.entity.Project;
import com.siase.task.entity.ProjectMember;
import com.siase.task.entity.Task;
import com.siase.task.entity.User;
import com.siase.task.enums.ProjectRole;
import com.siase.task.enums.TaskStatus;
import com.siase.task.repository.ProjectMemberRepository;
import com.siase.task.repository.ProjectRepository;
import com.siase.task.repository.TaskRepository;
import com.siase.task.repository.UserRepository;
import com.siase.task.service.IProjectAccessService;
import com.siase.task.service.IProjectService;
import com.siase.task.shared.constants.ApplicationConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static com.siase.task.shared.constants.ApplicationConstants.ALLOWED_TASK_SORT_FIELDS;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectServiceImpl implements IProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final IProjectAccessService accessService;

    @Override
    public Page<ProjectResponseDto> getAllProjects(Long ownerId, int pageNumber, int pageSize, String sortBy, String sortDir) {

        if (!ApplicationConstants.ALLOWED_PROJECT_SORT_FIELDS.contains(sortBy)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot sort by " + sortBy);
        }
        if (!sortDir.equalsIgnoreCase("asc") && !sortDir.equalsIgnoreCase("desc")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "sortDir must be asc or desc");
        }
        int safePageSize = Math.clamp(pageSize, 1, 20);

        int safePageNumber = Math.max(pageNumber, 0);
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(safePageNumber, safePageSize, sort);

        return projectRepository.findProjectsForUser(ownerId, pageable).map(this::mapProjectToDto);
    }

    @Transactional
    @Override
    public TaskResponseDto createTaskForProject(Long project_id, Long ownerId, TaskCreateRequestDto requestDto) {
        Project project = getProjectFromRepo(project_id, ownerId);
        Task newTask = taskRepository.save(new Task(null, requestDto.title(), requestDto.description(), TaskStatus.TODO, userRepository.getReferenceById(ownerId), project,null));
        return mapToDto(newTask);
    }

    @Override
    public Page<TaskResponseDto> getProjectTasks(Long projectId, Long ownerId, int pageNumber, int pageSize, String sortBy, String sortDir, TaskStatus status) {
        Project project = getProjectFromRepo(projectId, ownerId);

        if (!ALLOWED_TASK_SORT_FIELDS.contains(sortBy)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot sort by: " + sortBy);
        }

        if (!sortDir.equalsIgnoreCase("asc") && !sortDir.equalsIgnoreCase("desc")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "sortDir must be asc or desc");
        }

        int safePageSize = Math.clamp(pageSize, 1, 20);

        int safePageNumber = Math.max(pageNumber, 0);

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(safePageNumber, safePageSize, sort);

        Page<Task> page = status == null
                ? taskRepository.findByProjectId(projectId, pageable)
                : taskRepository.findByProjectIdAndStatus(projectId, status, pageable);
        return page.map(this::mapToDto);
    }

    @Override
    public ProjectResponseDto getProjectById(Long id, Long userId) {
        Project project = getProjectFromRepo(id, userId);
        return mapProjectToDto(project);
    }

    @Override
    @Transactional
    public void deleteProject(Long id, Long ownerId) {
        Project project = accessService.requireOwner(id, ownerId).getProject();
        projectMemberRepository.deleteByProjectId(id);
        taskRepository.deleteByProjectId(id);
        projectRepository.delete(project);
    }


    @Override
    @Transactional
    public ProjectResponseDto updateProject(Long id, Long ownerId, ProjectUpdateRequestDto dto) {
        Project project = accessService.requireOwner(id, ownerId).getProject();
        project.setName(dto.name());
        return mapProjectToDto(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDto createProject(ProjectCreateRequestDto createRequestDto, Long ownerId) {
        User owner = userRepository.getReferenceById(ownerId);
        Project project = projectRepository.save(
                new Project(null, createRequestDto.name(), owner));
        projectMemberRepository.save(
                new ProjectMember(null, project, owner, ProjectRole.OWNER));
        return mapProjectToDto(project);
    }

    @Override
    @Transactional
    public MemberResponseDto addMember(Long ownerId, Long projectId, AddMemberRequestDto dto) {
        Project project = accessService.requireOwner(projectId, ownerId).getProject();
        User user = userRepository.findByEmail(dto.email()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already a member");
        }

        ProjectMember member = projectMemberRepository.save(
                new ProjectMember(null, project, user, ProjectRole.MEMBER));
        return new MemberResponseDto(user.getId(), user.getEmail(), member.getRole());
    }

    @Override
    @Transactional
    public void removeMember(Long ownerId, Long projectId, Long userId) {
        accessService.requireOwner(projectId, ownerId);
        ProjectMember member = projectMemberRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Member not found"));

        if (member.getRole() == ProjectRole.OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The owner can't be removed");
        }

        taskRepository.clearAssignee(projectId, userId);
        projectMemberRepository.delete(member);
    }

    @Override
    public List<MemberResponseDto> findByProjectId(Long projectId, Long userId) {
        accessService.requireMember(projectId, userId);
        List<ProjectMember> members = projectMemberRepository.findByProjectId(projectId);
        return members.stream().map(this::mapToDto).toList();
    }
    private MemberResponseDto mapToDto(ProjectMember member){
        return new MemberResponseDto(member.getUser().getId(), member.getUser().getEmail(), member.getRole());
    }

    private ProjectResponseDto mapProjectToDto(Project project) {
        return new ProjectResponseDto(project.getId(), project.getName());
    }

    private Project getProjectFromRepo(Long id, Long ownerId) {
        return accessService.requireMember(id, ownerId).getProject();
    }

    private TaskResponseDto mapToDto(Task task) {
        return new TaskResponseDto(task.getId(), task.getTitle(), task.getDescription(), task.getStatus(),task.getAssignee()==null?null:task.getAssignee().getId());
    }
}
