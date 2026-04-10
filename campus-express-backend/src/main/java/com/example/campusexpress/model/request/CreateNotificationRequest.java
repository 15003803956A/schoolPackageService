package com.example.campusexpress.model.request;

import lombok.Data;

@Data
public class CreateNotificationRequest {

    private String content;
    private String publishAt;
}
