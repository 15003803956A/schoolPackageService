package com.example.campusexpress.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campusexpress.mapper.TaskMapper;
import com.example.campusexpress.mapper.UserMapper;
import com.example.campusexpress.model.entity.TaskEntity;
import com.example.campusexpress.model.entity.UserEntity;
import com.example.campusexpress.model.response.StatisticsResponse;
import org.springframework.stereotype.Service;

@Service
public class StatsService {

    private final AuthSupportService authSupportService;
    private final TaskMapper taskMapper;
    private final UserMapper userMapper;

    public StatsService(AuthSupportService authSupportService, TaskMapper taskMapper, UserMapper userMapper) {
        this.authSupportService = authSupportService;
        this.taskMapper = taskMapper;
        this.userMapper = userMapper;
    }

    public StatisticsResponse getStatistics(String authorizationHeader) {
        authSupportService.requireAdmin(authorizationHeader);
        return new StatisticsResponse(
                taskMapper.selectCount(null).intValue(),
                taskMapper.selectCount(new LambdaQueryWrapper<TaskEntity>().eq(TaskEntity::getStatus, "open")).intValue(),
                taskMapper.selectCount(new LambdaQueryWrapper<TaskEntity>().eq(TaskEntity::getStatus, "claimed")).intValue(),
                taskMapper.selectCount(new LambdaQueryWrapper<TaskEntity>().eq(TaskEntity::getStatus, "completed")).intValue(),
                userMapper.selectCount(null).intValue(),
                userMapper.selectCount(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getStatus, "active")).intValue(),
                userMapper.selectCount(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getStatus, "disabled")).intValue()
        );
    }
}
