package com.siase.task.repository;

import com.siase.task.entity.Task;
import com.siase.task.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task,Long> {
    void deleteByProjectId(Long id);
    Page<Task> findByProjectId(Long projectId, Pageable pageable);
    Page<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status, Pageable pageable);
    @Modifying
    @Query("""
       update Task t set t.assignee = null
       where t.project.id = :projectId and t.assignee.id = :userId
       """)
    void clearAssignee(@Param("projectId") Long projectId, @Param("userId") Long userId);
}
