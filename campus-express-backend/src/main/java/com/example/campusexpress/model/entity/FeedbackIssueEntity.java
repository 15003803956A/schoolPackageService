package com.example.campusexpress.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("feedback_issue")
public class FeedbackIssueEntity {

    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    @TableField("content")
    private String content;

    @TableField("created_by_id")
    private String createdById;

    @TableField("created_by_name")
    private String createdByName;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("status")
    private String status;

    @TableField("reply")
    private String reply;

    @TableField("replied_at")
    private LocalDateTime repliedAt;

    @TableField("replied_by_id")
    private String repliedById;

    @TableField("replied_by_name")
    private String repliedByName;

    @TableField("added_to_faq")
    private Boolean addedToFaq;
}
