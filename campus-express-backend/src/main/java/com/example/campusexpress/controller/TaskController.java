package com.example.campusexpress.controller;

import com.example.campusexpress.common.ApiResponse;
import com.example.campusexpress.model.request.CreateTaskRequest;
import com.example.campusexpress.model.request.UpdateTaskRequest;
import com.example.campusexpress.model.response.TaskResponse;
import com.example.campusexpress.service.TaskService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ApiResponse<List<TaskResponse>> listTasks() {
        return ApiResponse.success(taskService.listTasks());
    }

    @GetMapping("/{taskId}")
    public ApiResponse<TaskResponse> getTask(@PathVariable String taskId) {
        return ApiResponse.success(taskService.getTask(taskId));
    }

    @PostMapping
    public ApiResponse<TaskResponse> createTask(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestBody CreateTaskRequest request
    ) {
        return ApiResponse.success("任务发布成功", taskService.createTask(authorizationHeader, request));
    }

    @PostMapping("/{taskId}/claim")
    public ApiResponse<TaskResponse> claimTask(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable String taskId
    ) {
        return ApiResponse.success("接单成功", taskService.claimTask(authorizationHeader, taskId));
    }

    @PostMapping("/{taskId}/complete")
    public ApiResponse<TaskResponse> completeTask(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable String taskId
    ) {
        return ApiResponse.success("任务已完成", taskService.completeTask(authorizationHeader, taskId));
    }

    @PutMapping("/{taskId}")
    public ApiResponse<TaskResponse> updateTask(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable String taskId,
            @RequestBody UpdateTaskRequest request
    ) {
        return ApiResponse.success("任务已更新", taskService.updateTask(authorizationHeader, taskId, request));
    }

    @DeleteMapping("/{taskId}")
    public ApiResponse<Boolean> deleteTask(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable String taskId
    ) {
        return ApiResponse.success("任务已删除", taskService.deleteTask(authorizationHeader, taskId));
    }

    @PostMapping("/{taskId}/force-complete")
    public ApiResponse<TaskResponse> forceCompleteTask(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable String taskId
    ) {
        return ApiResponse.success("任务已强制完成", taskService.forceCompleteTask(authorizationHeader, taskId));
    }
}
