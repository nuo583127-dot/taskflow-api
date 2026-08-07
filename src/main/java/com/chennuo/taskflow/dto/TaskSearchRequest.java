package com.chennuo.taskflow.dto;

import com.chennuo.taskflow.entity.TaskPriority;
import com.chennuo.taskflow.entity.TaskStatus;

public record TaskSearchRequest(
        String keyword,
        TaskStatus status,
        TaskPriority priority,
        int page,
        int size
) {
}
