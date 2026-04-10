package com.example.campusexpress.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campusexpress.common.BusinessException;
import com.example.campusexpress.mapper.AuthTokenMapper;
import com.example.campusexpress.mapper.UserMapper;
import com.example.campusexpress.model.entity.AuthTokenEntity;
import com.example.campusexpress.model.entity.UserEntity;
import com.example.campusexpress.model.request.LoginRequest;
import com.example.campusexpress.model.request.RegisterRequest;
import com.example.campusexpress.model.response.AuthSessionResponse;
import com.example.campusexpress.model.response.UserResponse;
import com.example.campusexpress.util.DateTimeUtils;
import com.example.campusexpress.util.IdGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private static final String RESERVED_ADMIN_USERNAME = "admin";

    private final UserMapper userMapper;
    private final AuthTokenMapper authTokenMapper;

    public AuthService(UserMapper userMapper, AuthTokenMapper authTokenMapper) {
        this.userMapper = userMapper;
        this.authTokenMapper = authTokenMapper;
    }

    @Transactional
    public AuthSessionResponse register(RegisterRequest request) {
        String username = safeTrim(request.getUsername());
        String email = safeTrim(request.getEmail());
        String password = safeTrim(request.getPassword());

        if (username.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "用户名不能为空");
        }
        if (RESERVED_ADMIN_USERNAME.equals(username)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "admin 为保留用户名，不能注册");
        }
        if (password.length() <= 6) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "密码长度必须大于 6 位");
        }

        boolean exists = userMapper.selectCount(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, username)
                .or()
                .eq(UserEntity::getEmail, email)) > 0;
        if (exists) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "用户名或邮箱已存在");
        }

        UserEntity entity = new UserEntity();
        entity.setId(IdGenerator.nextId("user"));
        entity.setUsername(username);
        entity.setEmail(email);
        entity.setPassword(password);
        entity.setStatus("active");
        entity.setCreatedAt(LocalDateTime.now());
        userMapper.insert(entity);

        String token = issueToken(entity.getId());
        return new AuthSessionResponse(token, toUserResponse(entity));
    }

    @Transactional
    public AuthSessionResponse login(LoginRequest request) {
        UserEntity matchedUser = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, safeTrim(request.getUsername()))
                .eq(UserEntity::getPassword, safeTrim(request.getPassword())));

        if (matchedUser == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "用户名或密码错误");
        }
        if ("disabled".equals(matchedUser.getStatus())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, 403, "该账号已被停用，请联系管理员");
        }

        String token = issueToken(matchedUser.getId());
        return new AuthSessionResponse(token, toUserResponse(matchedUser));
    }

    public AuthSessionResponse profile(String authorizationHeader) {
        String token = extractBearerToken(authorizationHeader);
        AuthTokenEntity authToken = authTokenMapper.selectById(token);
        if (authToken == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, 401, "登录状态已失效，请重新登录");
        }

        UserEntity matchedUser = userMapper.selectById(authToken.getUserId());
        if (matchedUser == null || "disabled".equals(matchedUser.getStatus())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, 401, "登录状态已失效，请重新登录");
        }

        return new AuthSessionResponse(token, toUserResponse(matchedUser));
    }

    private String issueToken(String userId) {
        String token = "mock-token:" + userId + ":" + System.currentTimeMillis();

        AuthTokenEntity authToken = new AuthTokenEntity();
        authToken.setToken(token);
        authToken.setUserId(userId);
        authToken.setCreatedAt(LocalDateTime.now());
        authTokenMapper.insert(authToken);

        return token;
    }

    private String extractBearerToken(String authorizationHeader) {
        String header = safeTrim(authorizationHeader);
        String prefix = "Bearer ";
        if (!header.startsWith(prefix) || header.length() <= prefix.length()) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, 401, "登录状态已失效，请重新登录");
        }
        return header.substring(prefix.length()).trim();
    }

    private UserResponse toUserResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getStatus(),
                DateTimeUtils.format(entity.getCreatedAt())
        );
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
