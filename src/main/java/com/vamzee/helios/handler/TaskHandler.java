package com.vamzee.helios.handler;

import com.vamzee.helios.model.TaskType;

import java.util.Map;

public interface TaskHandler {

    boolean isApplicable(TaskType taskType);

    Map<String, Object> execute(Map<String, Object> payload);
}
