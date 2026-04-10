package com.example.campusexpress.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FeedbackIssueResponse {

    private String id;
    private String content;
    private String createdById;
    private String createdByName;
    private String createdAt;
    private String status;
    private String reply;
    private String repliedAt;
    private String repliedById;
    private String repliedByName;
    private Boolean addedToFaq;
}
