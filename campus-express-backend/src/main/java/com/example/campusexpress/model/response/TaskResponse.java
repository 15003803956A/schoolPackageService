package com.example.campusexpress.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TaskResponse {

    private String id;
    private String title;
    private String pickupLocation;
    private String pickupCode;
    private String deliveryLocation;
    private String contact;
    private String deadline;
    private Integer reward;
    private String description;
    private String status;
    private String publisherId;
    private String publisherName;
    private String assigneeId;
    private String assigneeName;
    private String createdAt;
    private String updatedAt;
    private String completedAt;
}
