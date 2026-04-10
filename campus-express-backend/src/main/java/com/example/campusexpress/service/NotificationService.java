package com.example.campusexpress.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campusexpress.common.BusinessException;
import com.example.campusexpress.mapper.AppNotificationMapper;
import com.example.campusexpress.model.entity.AppNotificationEntity;
import com.example.campusexpress.model.entity.UserEntity;
import com.example.campusexpress.model.request.CreateNotificationRequest;
import com.example.campusexpress.model.response.AppNotificationResponse;
import com.example.campusexpress.util.DateTimeUtils;
import com.example.campusexpress.util.IdGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final AppNotificationMapper notificationMapper;
    private final AuthSupportService authSupportService;

    public NotificationService(AppNotificationMapper notificationMapper, AuthSupportService authSupportService) {
        this.notificationMapper = notificationMapper;
        this.authSupportService = authSupportService;
    }

    public List<AppNotificationResponse> listNotifications() {
        return notificationMapper.selectList(new LambdaQueryWrapper<AppNotificationEntity>()
                        .orderByDesc(AppNotificationEntity::getPublishAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AppNotificationResponse createNotification(String authorizationHeader, CreateNotificationRequest request) {
        UserEntity admin = authSupportService.requireAdmin(authorizationHeader);
        String content = trimOrEmpty(request.getContent());
        if (content.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "通知内容不能为空");
        }
        if (trimOrEmpty(request.getPublishAt()).isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "通知时间不能为空");
        }

        AppNotificationEntity entity = new AppNotificationEntity();
        entity.setId(IdGenerator.nextId("notice"));
        entity.setContent(content);
        entity.setPublishAt(LocalDateTime.parse(request.getPublishAt(), DateTimeUtils.API_FORMATTER));
        entity.setCreatedById(admin.getId());
        entity.setCreatedByName(admin.getUsername());
        notificationMapper.insert(entity);
        return toResponse(entity);
    }

    @Transactional
    public boolean deleteNotification(String authorizationHeader, String notificationId) {
        authSupportService.requireAdmin(authorizationHeader);
        AppNotificationEntity entity = notificationMapper.selectById(notificationId);
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, 404, "通知不存在");
        }
        notificationMapper.deleteById(notificationId);
        return true;
    }

    private AppNotificationResponse toResponse(AppNotificationEntity entity) {
        return new AppNotificationResponse(
                entity.getId(),
                entity.getContent(),
                DateTimeUtils.format(entity.getPublishAt()),
                entity.getCreatedById(),
                entity.getCreatedByName()
        );
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
