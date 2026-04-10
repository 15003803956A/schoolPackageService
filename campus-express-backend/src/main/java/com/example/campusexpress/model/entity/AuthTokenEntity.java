package com.example.campusexpress.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("auth_token")
public class AuthTokenEntity {

    @TableId(value = "token", type = IdType.INPUT)
    private String token;

    @TableField("user_id")
    private String userId;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
