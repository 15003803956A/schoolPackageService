package com.example.campusexpress.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("faq_entry")
public class FaqEntryEntity {

    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    @TableField("question")
    private String question;

    @TableField("answer")
    private String answer;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
