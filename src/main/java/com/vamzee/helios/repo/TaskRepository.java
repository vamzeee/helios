package com.vamzee.helios.repo;

import com.vamzee.helios.model.Task;
import com.vamzee.helios.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, String> {

    List<Task> findByTaskStatusAndScheduledAtBefore(TaskStatus taskStatus, LocalDateTime scheduledAt);
}
