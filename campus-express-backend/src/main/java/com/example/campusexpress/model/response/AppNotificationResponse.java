package com.example.campusexpress.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AppNotificationResponse {

    private String id;
    private String content;
    private String publishAt;
    private String createdById;
    private String createdByName;
}
