package com.chennuo.taskflow.service;

import com.chennuo.taskflow.dto.PageResponse;
import com.chennuo.taskflow.dto.TaskCreateRequest;
import com.chennuo.taskflow.dto.TaskResponse;
import com.chennuo.taskflow.dto.TaskSearchRequest;
import com.chennuo.taskflow.dto.TaskStatusUpdateRequest;
import com.chennuo.taskflow.dto.TaskUpdateRequest;

public interface TaskService {

    TaskResponse create(TaskCreateRequest request);

    TaskResponse getById(Long id);

    PageResponse<TaskResponse> search(TaskSearchRequest request);

    TaskResponse update(Long id, TaskUpdateRequest request);

    TaskResponse updateStatus(Long id, TaskStatusUpdateRequest request);

    void delete(Long id);
}
