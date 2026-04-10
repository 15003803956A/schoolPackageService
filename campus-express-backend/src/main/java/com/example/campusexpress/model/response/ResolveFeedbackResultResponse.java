package com.example.campusexpress.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResolveFeedbackResultResponse {

    private FeedbackIssueResponse issue;
    private FaqEntryResponse faqEntry;
}
