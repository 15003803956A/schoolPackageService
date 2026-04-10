package com.example.campusexpress.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campusexpress.common.BusinessException;
import com.example.campusexpress.mapper.AuthTokenMapper;
import com.example.campusexpress.mapper.UserMapper;
import com.example.campusexpress.model.entity.AuthTokenEntity;
import com.example.campusexpress.model.entity.UserEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AuthSupportService {

    private final AuthTokenMapper authTokenMapper;
    private final UserMapper userMapper;

    public AuthSupportService(AuthTokenMapper authTokenMapper, UserMapper userMapper) {
        this.authTokenMapper = authTokenMapper;
        this.userMapper = userMapper;
    }

    public UserEntity requireActiveUser(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.trim().isEmpty()) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, 401, "请先登录后再操作");
        }

        String token = extractBearerToken(authorizationHeader);
        AuthTokenEntity authToken = authTokenMapper.selectById(token);
        if (authToken == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, 401, "当前账号不可用，请重新登录");
        }

        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getId, authToken.getUserId()));
        if (user == null || "disabled".equals(user.getStatus())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, 401, "当前账号不可用，请重新登录");
        }

        return user;
    }

    public UserEntity requireAdmin(String authorizationHeader) {
        UserEntity user = requireActiveUser(authorizationHeader);
        if (!"admin".equals(user.getUsername())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, 403, "无权限执行该操作");
        }
        return user;
    }

    private String extractBearerToken(String authorizationHeader) {
        String trimmed = authorizationHeader.trim();
        String prefix = "Bearer ";
        if (!trimmed.startsWith(prefix) || trimmed.length() <= prefix.length()) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, 401, "当前账号不可用，请重新登录");
        }
        return trimmed.substring(prefix.length()).trim();
    }
}
