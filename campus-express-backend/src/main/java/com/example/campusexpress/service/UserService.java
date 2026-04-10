package com.example.campusexpress.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campusexpress.common.BusinessException;
import com.example.campusexpress.mapper.TaskMapper;
import com.example.campusexpress.mapper.UserMapper;
import com.example.campusexpress.model.entity.TaskEntity;
import com.example.campusexpress.model.entity.UserEntity;
import com.example.campusexpress.model.request.UpdateProfileRequest;
import com.example.campusexpress.model.response.UserResponse;
import com.example.campusexpress.util.DateTimeUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private static final String RESERVED_ADMIN_USERNAME = "admin";

    private final UserMapper userMapper;
    private final TaskMapper taskMapper;
    private final AuthSupportService authSupportService;

    public UserService(UserMapper userMapper, TaskMapper taskMapper, AuthSupportService authSupportService) {
        this.userMapper = userMapper;
        this.taskMapper = taskMapper;
        this.authSupportService = authSupportService;
    }

    public List<UserResponse> listUsers(String authorizationHeader) {
        authSupportService.requireAdmin(authorizationHeader);
        return userMapper.selectList(new LambdaQueryWrapper<UserEntity>().orderByAsc(UserEntity::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse updateUserStatus(String authorizationHeader, String userId, String status) {
        authSupportService.requireAdmin(authorizationHeader);
        UserEntity targetUser = userMapper.selectById(userId);
        if (targetUser == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, 404, "用户不存在");
        }
        if ("admin".equals(targetUser.getUsername()) && "disabled".equals(status)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "管理员账号不能被停用");
        }
        targetUser.setStatus(status);
        userMapper.updateById(targetUser);
        return toResponse(targetUser);
    }

    @Transactional
    public UserResponse updateProfile(String authorizationHeader, String userId, UpdateProfileRequest request) {
        UserEntity currentUser = authSupportService.requireActiveUser(authorizationHeader);
        if (!currentUser.getId().equals(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, 403, "无权限修改该用户");
        }

        UserEntity targetUser = userMapper.selectById(userId);
        if (targetUser == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, 404, "用户不存在");
        }

        String username = trimOrEmpty(request.getUsername());
        String email = trimOrEmpty(request.getEmail());
        String password = request.getPassword() == null ? "" : request.getPassword().trim();

        if (username.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "用户名不能为空");
        }
        if (RESERVED_ADMIN_USERNAME.equals(username) && !RESERVED_ADMIN_USERNAME.equals(targetUser.getUsername())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "admin 为保留用户名，不能修改为该名称");
        }

        boolean duplicated = userMapper.selectCount(new LambdaQueryWrapper<UserEntity>()
                .ne(UserEntity::getId, userId)
                .and(wrapper -> wrapper.eq(UserEntity::getUsername, username).or().eq(UserEntity::getEmail, email))) > 0;
        if (duplicated) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "用户名或邮箱已存在");
        }
        if (!password.isEmpty() && password.length() <= 6) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "密码长度必须大于 6 位");
        }

        targetUser.setUsername(username);
        targetUser.setEmail(email);
        if (!password.isEmpty()) {
            targetUser.setPassword(password);
        }
        userMapper.updateById(targetUser);

        List<TaskEntity> tasks = taskMapper.selectList(new LambdaQueryWrapper<TaskEntity>()
                .and(wrapper -> wrapper.eq(TaskEntity::getPublisherId, userId).or().eq(TaskEntity::getAssigneeId, userId)));
        for (TaskEntity task : tasks) {
            if (userId.equals(task.getPublisherId())) {
                task.setPublisherName(username);
            }
            if (userId.equals(task.getAssigneeId())) {
                task.setAssigneeName(username);
            }
            taskMapper.updateById(task);
        }

        return toResponse(targetUser);
    }

    public String buildUpdateProfileMessage(String previousUsername, String nextUsername) {
        return previousUsername.equals(nextUsername) ? "个人信息已更新" : "个人信息和任务关联昵称已更新";
    }

    public UserEntity getUserOrThrow(String userId) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, 404, "用户不存在");
        }
        return user;
    }

    public UserResponse toResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getStatus(),
                DateTimeUtils.format(entity.getCreatedAt())
        );
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
