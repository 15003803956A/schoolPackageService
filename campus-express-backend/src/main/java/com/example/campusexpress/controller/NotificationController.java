package com.example.campusexpress.controller;

import com.example.campusexpress.common.ApiResponse;
import com.example.campusexpress.model.request.CreateNotificationRequest;
import com.example.campusexpress.model.response.AppNotificationResponse;
import com.example.campusexpress.service.NotificationService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ApiResponse<List<AppNotificationResponse>> listNotifications() {
        return ApiResponse.success(notificationService.listNotifications());
    }

    @PostMapping
    public ApiResponse<AppNotificationResponse> createNotification(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestBody CreateNotificationRequest request
    ) {
        return ApiResponse.success("通知已发送", notificationService.createNotification(authorizationHeader, request));
    }

    @DeleteMapping("/{notificationId}")
    public ApiResponse<Boolean> deleteNotification(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable String notificationId
    ) {
        return ApiResponse.success("通知已删除", notificationService.deleteNotification(authorizationHeader, notificationId));
    }
}
