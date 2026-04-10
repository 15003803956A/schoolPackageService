package com.example.campusexpress.model.request;

import lombok.Data;

@Data
public class ResolveFeedbackIssueRequest {

    private String reply;
    private Boolean addToFaq;
}
