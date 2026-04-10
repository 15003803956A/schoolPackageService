package com.example.campusexpress.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("task")
public class TaskEntity {

    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    @TableField("title")
    private String title;

    @TableField("pickup_location")
    private String pickupLocation;

    @TableField("pickup_code")
    private String pickupCode;

    @TableField("delivery_location")
    private String deliveryLocation;

    @TableField("contact")
    private String contact;

    @TableField("deadline")
    private LocalDateTime deadline;

    @TableField("reward")
    private BigDecimal reward;

    @TableField("description")
    private String description;

    @TableField("status")
    private String status;

    @TableField("publisher_id")
    private String publisherId;

    @TableField("publisher_name")
    private String publisherName;

    @TableField("assignee_id")
    private String assigneeId;

    @TableField("assignee_name")
    private String assigneeName;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    @TableField("completed_at")
    private LocalDateTime completedAt;
}
