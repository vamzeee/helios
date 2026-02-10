CREATE TABLE tasks (
                       id VARCHAR(36) PRIMARY KEY,
                       task_type VARCHAR(100) NOT NULL,
                       payload JSONB NOT NULL,
                       task_status VARCHAR(20) NOT NULL,
                       created_at TIMESTAMP NOT NULL,
                       scheduled_at TIMESTAMP NOT NULL,
                       started_at TIMESTAMP,
                       completed_at TIMESTAMP,
                       worker_id VARCHAR(100),
                       retry_count INTEGER NOT NULL DEFAULT 0,
                       max_retries INTEGER NOT NULL DEFAULT 3,
                       result JSONB,
                       error TEXT
);

CREATE INDEX idx_tasks_status ON tasks(task_status);
CREATE INDEX idx_tasks_scheduled_at ON tasks(scheduled_at);
CREATE INDEX idx_tasks_status_scheduled ON tasks(task_status, scheduled_at);