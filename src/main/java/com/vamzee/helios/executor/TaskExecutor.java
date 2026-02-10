package com.vamzee.helios.executor;

import com.vamzee.helios.exception.InvalidTaskTypeException;
import com.vamzee.helios.handler.TaskHandler;
import com.vamzee.helios.model.Task;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@Slf4j
public class TaskExecutor {

    private final List<TaskHandler> taskHandlers;


    public TaskExecutor(List<TaskHandler> taskHandlers) {
        this.taskHandlers = taskHandlers;
    }

    public Map<String, Object> executeTask(Task task) {

        log.info("Received task [{}] of type [{}]. Searching for an appropriate handler.....",task.getId(), task.getTaskType().toString());

        Optional<TaskHandler> taskHandler = taskHandlers.stream()
                                                        .filter(handler -> handler.isApplicable(task.getTaskType()))
                                                        .findFirst();

        if(taskHandler.isEmpty()) {
            throw new InvalidTaskTypeException(String.format("No handler found for task type : %s", task.getTaskType()));
        }

        log.info("Task handler found. Executing task......");

        return taskHandler.get().execute(task.getPayload());
    }
}
