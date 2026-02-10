package com.vamzee.helios.service;

import com.vamzee.helios.executor.TaskExecutor;
import com.vamzee.helios.model.Task;
import com.vamzee.helios.model.TaskStatus;
import com.vamzee.helios.repo.TaskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkerService {

    private final TaskRepository taskRepository;

    private final TaskExecutor taskExecutor;

    private final String workerId = "worker-" + UUID.randomUUID().toString().substring(0,4);

    @Scheduled(fixedRate = 60000)
    public void pollForQueuedTasks() {

        log.info("[{}] --- Polling for queued tasks", workerId);

        List<Task> readyTasks = findQueuedTasks();

        if(readyTasks.isEmpty()) {
            log.info("[{}] --- No tasks queued for execution", workerId);
        }
        else {
            log.info("[{}] --- found {} queued task(s)", workerId, readyTasks.size());

            for (Task task : readyTasks)
                processTask(task);
        }
    }

    private List<Task> findQueuedTasks() {
        LocalDateTime time = LocalDateTime.now();
        return taskRepository.findByTaskStatusAndScheduledAtBefore(TaskStatus.QUEUED, time);
    }

    @Transactional
    protected void processTask(Task task) {
        try {
            log.info("[{}] --- Claiming task : {} (type : {})", workerId, task.getId(), task.getTaskType().toString());

            task.markRunning(workerId);
            taskRepository.save(task);

            Map<String, Object> result = taskExecutor.executeTask(task);
            result.put("executedBy", workerId);
            result.put("executedAt", LocalDateTime.now().toString());

            task.markCompleted(result);
            taskRepository.save(task);

            log.info("[{}] --- Task completed: {}", workerId, task.getId());
        } catch (Exception e) {
            log.error("[{}] --- Task failed: {} - {}", workerId, task.getId(), e.getMessage());

            task.markFailed(e.getMessage());
            taskRepository.save(task);

            if (task.canRetry()) {
                log.info("[{}] --- Task will be retried ({}/{})", workerId,
                        task.getRetryCount(), task.getMaxRetries());

                task.setTaskStatus(TaskStatus.QUEUED);
                task.setWorkerId(null);
                task.setStartedAt(null);
                taskRepository.save(task);
            } else {
                log.warn("[{}] --- Task permanently failed after {} retries",
                        workerId, task.getMaxRetries());
            }
        }
    }
}
