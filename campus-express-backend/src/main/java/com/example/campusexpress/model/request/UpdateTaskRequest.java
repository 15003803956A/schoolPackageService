package com.example.campusexpress.model.request;

import lombok.Data;

@Data
public class UpdateTaskRequest {

    private String title;
    private String pickupLocation;
    private String pickupCode;
    private String deliveryLocation;
    private String contact;
    private String deadline;
    private Integer reward;
    private String description;
}
