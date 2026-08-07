package com.chennuo.taskflow.service.impl;

import com.chennuo.taskflow.dto.PageResponse;
import com.chennuo.taskflow.dto.TaskCreateRequest;
import com.chennuo.taskflow.dto.TaskResponse;
import com.chennuo.taskflow.dto.TaskSearchRequest;
import com.chennuo.taskflow.dto.TaskStatusUpdateRequest;
import com.chennuo.taskflow.dto.TaskUpdateRequest;
import com.chennuo.taskflow.entity.Task;
import com.chennuo.taskflow.entity.TaskPriority;
import com.chennuo.taskflow.entity.TaskStatus;
import com.chennuo.taskflow.exception.TaskNotFoundException;
import com.chennuo.taskflow.repository.TaskRepository;
import com.chennuo.taskflow.security.CurrentUserService;
import com.chennuo.taskflow.service.TaskService;
import com.chennuo.taskflow.spec.TaskSpecifications;
import com.chennuo.taskflow.web.TaskMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final CurrentUserService currentUserService;

    public TaskServiceImpl(TaskRepository taskRepository, CurrentUserService currentUserService) {
        this.taskRepository = taskRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    public TaskResponse create(TaskCreateRequest request) {
        Task task = new Task();
        task.setOwner(currentUserService.requireCurrentUser());
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setStatus(request.status() == null ? TaskStatus.TODO : request.status());
        task.setPriority(request.priority() == null ? TaskPriority.MEDIUM : request.priority());
        task.setDueDate(request.dueDate());
        return TaskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getById(Long id) {
        return TaskMapper.toResponse(findTask(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> search(TaskSearchRequest request) {
        int page = Math.max(request.page(), 0);
        int size = clampSize(request.size());
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        Long ownerId = currentUserService.requireCurrentUser().getId();
        Specification<Task> spec = TaskSpecifications.byCriteria(
                ownerId,
                request.keyword(),
                request.status(),
                request.priority()
        );
        Page<TaskResponse> result = taskRepository.findAll(spec, pageRequest).map(TaskMapper::toResponse);
        return new PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    public TaskResponse update(Long id, TaskUpdateRequest request) {
        Task task = findTask(id);
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setStatus(request.status() == null ? TaskStatus.TODO : request.status());
        task.setPriority(request.priority() == null ? TaskPriority.MEDIUM : request.priority());
        task.setDueDate(request.dueDate());
        return TaskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    public TaskResponse updateStatus(Long id, TaskStatusUpdateRequest request) {
        Task task = findTask(id);
        task.setStatus(request.status());
        return TaskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    public void delete(Long id) {
        Task task = findTask(id);
        taskRepository.delete(task);
    }

    private Task findTask(Long id) {
        Long ownerId = currentUserService.requireCurrentUser().getId();
        return taskRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    private int clampSize(int size) {
        if (size <= 0) {
            return 10;
        }
        return Math.min(size, 100);
    }
}
