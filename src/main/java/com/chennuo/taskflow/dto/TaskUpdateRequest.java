package com.chennuo.taskflow.dto;

import com.chennuo.taskflow.entity.TaskPriority;
import com.chennuo.taskflow.entity.TaskStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskUpdateRequest(
        @NotBlank(message = "任务标题不能为空")
        @Size(max = 120, message = "任务标题不能超过 120 个字符")
        String title,
        @Size(max = 500, message = "任务描述不能超过 500 个字符")
        String description,
        TaskStatus status,
        TaskPriority priority,
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dueDate
) {
}
