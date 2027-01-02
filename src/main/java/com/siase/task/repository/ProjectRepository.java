package com.siase.task.repository;

import com.siase.task.entity.Project;
import com.siase.task.entity.Task;
import com.siase.task.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project,Long> {
    @Query("""
       select p from Project p
       where exists (select 1 from ProjectMember m
                     where m.project = p and m.user.id = :userId)
       """)
    Page<Project> findProjectsForUser(@Param("userId") Long userId, Pageable pageable);
}
