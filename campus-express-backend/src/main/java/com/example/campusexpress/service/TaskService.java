package com.example.campusexpress.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campusexpress.common.BusinessException;
import com.example.campusexpress.mapper.TaskMapper;
import com.example.campusexpress.model.entity.TaskEntity;
import com.example.campusexpress.model.entity.UserEntity;
import com.example.campusexpress.model.request.CreateTaskRequest;
import com.example.campusexpress.model.request.UpdateTaskRequest;
import com.example.campusexpress.model.response.TaskResponse;
import com.example.campusexpress.util.DateTimeUtils;
import com.example.campusexpress.util.IdGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final TaskMapper taskMapper;
    private final AuthSupportService authSupportService;

    public TaskService(TaskMapper taskMapper, AuthSupportService authSupportService) {
        this.taskMapper = taskMapper;
        this.authSupportService = authSupportService;
    }

    public List<TaskResponse> listTasks() {
        return taskMapper.selectList(new LambdaQueryWrapper<TaskEntity>()
                        .orderByDesc(TaskEntity::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TaskResponse getTask(String taskId) {
        return toResponse(findTaskOrThrow(taskId));
    }

    @Transactional
    public TaskResponse createTask(String authorizationHeader, CreateTaskRequest request) {
        UserEntity user = authSupportService.requireActiveUser(authorizationHeader);

        if (isBlank(request.getTitle())
                || isBlank(request.getPickupLocation())
                || isBlank(request.getPickupCode())
                || isBlank(request.getDeliveryLocation())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "请填写完整的任务信息");
        }

        TaskEntity entity = new TaskEntity();
        entity.setId(IdGenerator.nextId("task"));
        entity.setTitle(request.getTitle().trim());
        entity.setPickupLocation(request.getPickupLocation().trim());
        entity.setPickupCode(request.getPickupCode().trim());
        entity.setDeliveryLocation(request.getDeliveryLocation().trim());
        entity.setContact(trimOrEmpty(request.getContact()));
        entity.setDeadline(parseDateTime(request.getDeadline()));
        entity.setReward(BigDecimal.valueOf(request.getReward() == null ? 0 : request.getReward()));
        entity.setDescription(trimOrEmpty(request.getDescription()));
        entity.setStatus("open");
        entity.setPublisherId(user.getId());
        entity.setPublisherName(user.getUsername());
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(entity.getCreatedAt());
        taskMapper.insert(entity);
        return toResponse(entity);
    }

    @Transactional
    public TaskResponse claimTask(String authorizationHeader, String taskId) {
        UserEntity user = authSupportService.requireActiveUser(authorizationHeader);
        TaskEntity task = findTaskOrThrow(taskId);

        if (user.getId().equals(task.getPublisherId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "不能接取自己发布的任务");
        }
        if (!"open".equals(task.getStatus())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "该任务已被接取，请刷新列表");
        }

        task.setStatus("claimed");
        task.setAssigneeId(user.getId());
        task.setAssigneeName(user.getUsername());
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        return toResponse(task);
    }

    @Transactional
    public TaskResponse completeTask(String authorizationHeader, String taskId) {
        UserEntity user = authSupportService.requireActiveUser(authorizationHeader);
        TaskEntity task = findTaskOrThrow(taskId);

        if (!user.getId().equals(task.getAssigneeId())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, 403, "只有接单人可以标记完成");
        }

        LocalDateTime now = LocalDateTime.now();
        task.setStatus("completed");
        task.setCompletedAt(now);
        task.setUpdatedAt(now);
        taskMapper.updateById(task);
        return toResponse(task);
    }

    @Transactional
    public TaskResponse updateTask(String authorizationHeader, String taskId, UpdateTaskRequest request) {
        authSupportService.requireAdmin(authorizationHeader);
        TaskEntity task = findTaskOrThrow(taskId);

        if (!isBlank(request.getTitle())) {
            task.setTitle(request.getTitle().trim());
        }
        if (!isBlank(request.getPickupLocation())) {
            task.setPickupLocation(request.getPickupLocation().trim());
        }
        if (!isBlank(request.getPickupCode())) {
            task.setPickupCode(request.getPickupCode().trim());
        }
        if (!isBlank(request.getDeliveryLocation())) {
            task.setDeliveryLocation(request.getDeliveryLocation().trim());
        }
        if (!isBlank(request.getContact())) {
            task.setContact(request.getContact().trim());
        }
        if (!isBlank(request.getDeadline())) {
            task.setDeadline(parseDateTime(request.getDeadline()));
        }
        if (request.getReward() != null) {
            task.setReward(BigDecimal.valueOf(request.getReward()));
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription().trim());
        }

        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        return toResponse(task);
    }

    @Transactional
    public boolean deleteTask(String authorizationHeader, String taskId) {
        UserEntity user = authSupportService.requireActiveUser(authorizationHeader);
        TaskEntity task = findTaskOrThrow(taskId);
        boolean isAdmin = "admin".equals(user.getUsername());
        boolean isPublisher = user.getId().equals(task.getPublisherId());

        if (!isAdmin && !isPublisher) {
            throw new BusinessException(HttpStatus.FORBIDDEN, 403, "只能删除自己发布的任务");
        }
        if (!isAdmin && !"open".equals(task.getStatus())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "任务已被接取，当前不能删除");
        }

        taskMapper.deleteById(taskId);
        return true;
    }

    @Transactional
    public TaskResponse forceCompleteTask(String authorizationHeader, String taskId) {
        UserEntity admin = authSupportService.requireAdmin(authorizationHeader);
        TaskEntity task = findTaskOrThrow(taskId);

        if (task.getAssigneeId() == null || task.getAssigneeId().trim().isEmpty()) {
            task.setAssigneeId(admin.getId());
            task.setAssigneeName(admin.getUsername());
        }

        LocalDateTime now = LocalDateTime.now();
        task.setStatus("completed");
        task.setCompletedAt(now);
        task.setUpdatedAt(now);
        taskMapper.updateById(task);
        return toResponse(task);
    }

    private TaskEntity findTaskOrThrow(String taskId) {
        TaskEntity task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, 404, "任务不存在");
        }
        return task;
    }

    private TaskResponse toResponse(TaskEntity entity) {
        return new TaskResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getPickupLocation(),
                entity.getPickupCode(),
                entity.getDeliveryLocation(),
                entity.getContact(),
                DateTimeUtils.format(entity.getDeadline()),
                entity.getReward() == null ? null : entity.getReward().intValue(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getPublisherId(),
                entity.getPublisherName(),
                entity.getAssigneeId(),
                entity.getAssigneeName(),
                DateTimeUtils.format(entity.getCreatedAt()),
                DateTimeUtils.format(entity.getUpdatedAt()),
                DateTimeUtils.format(entity.getCompletedAt())
        );
    }

    private LocalDateTime parseDateTime(String value) {
        try {
            return LocalDateTime.parse(value, DateTimeUtils.API_FORMATTER);
        } catch (Exception ex) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "时间格式不正确");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
