package com.chennuo.taskflow.dto;

import com.chennuo.taskflow.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateRequest(
        @NotNull(message = "任务状态不能为空")
        TaskStatus status
) {
}
