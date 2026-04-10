package com.example.campusexpress.controller;

import com.example.campusexpress.common.ApiResponse;
import com.example.campusexpress.model.entity.UserEntity;
import com.example.campusexpress.model.request.UpdateProfileRequest;
import com.example.campusexpress.model.request.UpdateUserStatusRequest;
import com.example.campusexpress.model.response.UserResponse;
import com.example.campusexpress.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<List<UserResponse>> listUsers(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        return ApiResponse.success(userService.listUsers(authorizationHeader));
    }

    @PatchMapping("/{userId}/status")
    public ApiResponse<UserResponse> updateUserStatus(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable String userId,
            @RequestBody UpdateUserStatusRequest request
    ) {
        return ApiResponse.success("用户状态已更新", userService.updateUserStatus(authorizationHeader, userId, request.getStatus()));
    }

    @PutMapping("/{userId}/profile")
    public ApiResponse<UserResponse> updateProfile(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable String userId,
            @RequestBody UpdateProfileRequest request
    ) {
        UserEntity originalUser = userService.getUserOrThrow(userId);
        UserResponse response = userService.updateProfile(authorizationHeader, userId, request);
        return ApiResponse.success(userService.buildUpdateProfileMessage(originalUser.getUsername(), response.getUsername()), response);
    }
}
