package com.vamzee.helios.controller;

import com.vamzee.helios.model.Task;
import com.vamzee.helios.repo.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TaskController {

    private final TaskRepository taskRepository;

    @PostMapping("/create-task")
    public void createTestTask() {
        Task task = Task.builder()
                        .payload(Map.of("message", "Hello!", "number", 42))
                        .build();

        taskRepository.save(task);
    }

    @GetMapping("tasks")
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }
}
