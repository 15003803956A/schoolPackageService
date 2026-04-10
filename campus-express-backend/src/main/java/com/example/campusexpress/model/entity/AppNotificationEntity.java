package com.example.campusexpress.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("app_notification")
public class AppNotificationEntity {

    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    @TableField("content")
    private String content;

    @TableField("publish_at")
    private LocalDateTime publishAt;

    @TableField("created_by_id")
    private String createdById;

    @TableField("created_by_name")
    private String createdByName;
}
