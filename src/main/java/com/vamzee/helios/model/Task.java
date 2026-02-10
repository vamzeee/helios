package com.vamzee.helios.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "tasks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    @Id
    @Column(updatable = false, nullable = false)
    private String id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TaskType taskType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus taskStatus;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private String workerId;

    @Column(nullable = false)
    private Integer retryCount;

    @Column(nullable = false)
    private Integer maxRetries;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> result;

    private String error;

    public boolean isReady() {
        return taskStatus == TaskStatus.QUEUED &&
                !LocalDateTime.now().isBefore(scheduledAt);
    }

    public boolean canRetry() {
        return retryCount < maxRetries;
    }

    public void markRunning(String workerId) {
        this.taskStatus = TaskStatus.RUNNING;
        this.workerId = workerId;
        this.startedAt = LocalDateTime.now();
    }

    public void markCompleted(Map<String, Object> result) {
        this.taskStatus = TaskStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.result = result;
    }

    public void markFailed(String errorMessage) {
        this.taskStatus = TaskStatus.FAILED;
        this.completedAt = LocalDateTime.now();
        this.error = errorMessage;
        this.retryCount++;
    }

    @PrePersist
    protected void whenCreated() {
        if(id == null)
            id = UUID.randomUUID().toString();
        if(taskType == null)
            taskType = TaskType.SEND_MAIL;
        if(taskStatus == null)
            taskStatus = TaskStatus.QUEUED;
        if(createdAt == null)
            createdAt = LocalDateTime.now();
        if(scheduledAt == null)
            scheduledAt = LocalDateTime.now();
        if(retryCount == null)
            retryCount = 0;
        if(maxRetries == null)
            maxRetries = 3;
    }
}
